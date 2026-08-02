/* ══════════════════════════════════════════════════════════════════
   app.js — общая логика (СТРОГО ЧЕРЕЗ API)
══════════════════════════════════════════════════════════════════ */
// const API = 'http://localhost:8080';
// const API = '';
const API = `http://${window.location.hostname}:8080`;
/* ─── API helper ──────────────────────────────────────────────── */
async function apiFetch(path, opts = {}) {
  const headers = { ...opts.headers };

  // Если отправляем FormData — НЕ устанавливаем Content-Type
  if (!(opts.body instanceof FormData)) {
    headers['Content-Type'] = 'application/json';
  }

  const res = await fetch(API + path, {
    credentials: 'include',
    headers,
    ...opts,
  });

  if (!res.ok) {
    let msg = 'Ошибка сервера';
    try { const d = await res.json(); msg = d.message || d.error || msg; } catch {}
    throw new Error(msg);
  }
  if (res.status === 204) return null;
  return res.json();
}

/* ─── PRODUCTS (Загрузка из БД) ──────────────────────────────── */
let _productsCache = null;

// Отдельная persistent-карта productId -> sizes.
// ВАЖНО: не перезаписывается целиком при каждом loadProducts() (например, при поиске
// или смене фильтров в каталоге), а только дополняется — иначе quickAdd() на карточках
// из другого списка (главная страница, старые результаты поиска и т.п.) не найдёт
// размеры товара и снова пропустит его в корзину без размера.
window._productSizeMap = window._productSizeMap || {};

async function loadProducts(params = {}) {
  const query = new URLSearchParams();
  if (params.category) query.append('category', params.category);
  if (params.gender)   query.append('gender', params.gender);
  if (params.search) query.append('search', params.search);
  query.append('page', params.page || '0');
  query.append('size', params.size || '100');

  try {
    const data = await apiFetch('/api/v1/products?' + query.toString());

    // Spring Data возвращает объект Page { content: [], totalPages, totalElements }
    const items = data.content || data;

    _productsCache = items.map(p => ({
      id:        p.id,
      uuid:      p.uuid || p.article,
      name:      p.name,
      price:     p.salePrice,
      oldPrice:  p.oldPrice || null,
      category:  p.category,
      gender:    p.gender || 'unisex',
      badge:     p.badge || null,
      sizes:     p.sizes || [],
      image:     p.image ? API + p.image : null,
      imageUrls: (p.imageUrls || []).map(u => API + u),
      desc:      p.description,
      material:  p.material,
    }));

    // Дополняем карту размеров (см. комментарий выше)
    _productsCache.forEach(p => { window._productSizeMap[p.id] = p.sizes; });

    return _productsCache;
  } catch (e) {
    console.error('Ошибка загрузки товаров:', e.message);
    _productsCache = [];
    return _productsCache;
  }
}

function getCachedProducts() {
  return _productsCache || [];
}

/* ─── CART (Асинхронная работа с бэкендом, с учётом размера) ──── */
const Cart = {
  _data: null, // Кэш ответа от бэкенда (CartSummary)

  // Синхронизация корзины с бэкендом
  async sync() {
    if (!Auth.isLoggedIn()) {
      this._data = null;
      this.updateUI();
      return;
    }
    try {
      this._data = await apiFetch('/api/v1/cart');
    } catch (e) {
      this._data = null;
    }
    this.updateUI();
  },

  // Нормализуем DTO бэкенда (CartItemResponse) в удобную для фронта форму.
  // Бэк отдаёт: productId, productName, quantity, priceSnapshot, currentPrice, imageUrl, size, subtotal
  get() {
    return (this._data?.items || []).map(i => ({
      productId: i.productId,
      name:      i.productName,
      size:      i.size || '',
      qty:       i.quantity,
      price:     i.currentPrice,           // актуальная цена; для зафиксированной используйте i.priceSnapshot
      image:     i.imageUrl ? API + i.imageUrl : null,
      subtotal:  i.subtotal,
      // Композитный ключ: позиция уникальна по товару + размеру
      key:       `${i.productId}|${i.size || ''}`,
    }));
  },

  total() { return this._data?.totalPrice || 0; },
  count() { return this._data?.totalQuantity || 0; },

  async add(productId, size = '') {
    if (!Auth.isLoggedIn()) {
      window.location.href = 'auth.html?next=' + encodeURIComponent(window.location.href);
      return;
    }
    try {
      const q = new URLSearchParams({ delta: '1', size: size || '' });
      await apiFetch(`/api/v1/cart/items/${productId}?${q.toString()}`, { method: 'POST' });
      await this.sync();
      showToast('Товар добавлен в корзину', 'success');
    } catch (e) {
      showToast(e.message, 'error');
    }
  },

  async setQty(productId, size, quantity) {
    try {
      const q = new URLSearchParams({ quantity: String(quantity), size: size || '' });
      await apiFetch(`/api/v1/cart/items/${productId}?${q.toString()}`, { method: 'PUT' });
      await this.sync();
    } catch (e) {
      showToast(e.message, 'error');
    }
  },

  async remove(productId, size) {
    try {
      const q = new URLSearchParams({ size: size || '' });
      await apiFetch(`/api/v1/cart/items/${productId}?${q.toString()}`, { method: 'DELETE' });
      await this.sync();
    } catch (e) {
      showToast(e.message, 'error');
    }
  },

  async clear() {
    try {
      await apiFetch('/api/v1/cart', { method: 'DELETE' });
      await this.sync();
    } catch (e) {
      showToast(e.message, 'error');
    }
  },

  updateUI() {
    const el = document.getElementById('cartCount');
    if (el) {
      const n = this.count();
      el.textContent = n;
      el.classList.toggle('visible', n > 0);
    }
    if (typeof renderCart === 'function') renderCart();
  }
};

/* ─── AUTH ────────────────────────────────────────────────────── */
const Auth = {
  isLoggedIn() { return !!sessionStorage.getItem('user'); },
  getUser()    { try { return JSON.parse(sessionStorage.getItem('user')); } catch { return null; } },
  login(u)     { sessionStorage.setItem('user', JSON.stringify(u)); Auth.updateUI(); },

  async logout() {
    try {
      await apiFetch('/api/v1/auth/logout', { method: 'POST' });
    } catch {}
    sessionStorage.removeItem('user');
    Auth.updateUI();
    window.location.href = 'index.html';
  },

  isAdmin(u) {
    u = u || Auth.getUser();
    return u && (u.role === 'ADMIN' || u.role === 'ROLE_ADMIN');
  },

  updateUI() {
    const btn = document.getElementById('authBtn');
    const logoutBtn = document.getElementById('logoutBtn');
    const u = Auth.getUser();
    if (btn) {
      if (u) {
        btn.textContent = Auth.isAdmin(u) ? 'Админ' : (u.firstName || 'Профиль');
        btn.href = Auth.isAdmin(u) ? 'admin.html' : '#';
      } else {
        btn.textContent = 'Войти';
        btn.href = 'auth.html';
      }
    }
    if (logoutBtn) logoutBtn.hidden = !u;
  }
};

/* ─── SEARCH ──────────────────────────────────────────────────── */
function openSearch() {
  document.getElementById('searchOverlay').classList.add('open');
  setTimeout(() => document.getElementById('searchInput')?.focus(), 100);
}
function closeSearch() {
  document.getElementById('searchOverlay').classList.remove('open');
  const inp = document.getElementById('searchInput');
  const res = document.getElementById('searchResults');
  if (inp) inp.value = '';
  if (res) res.innerHTML = '';
}
document.addEventListener('keydown', e => { if (e.key === 'Escape') closeSearch(); });

let searchTimeout;
document.addEventListener('input', e => {
  if (e.target.id !== 'searchInput') return;
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(async () => {
    const q = e.target.value.trim().toLowerCase();
    const res = document.getElementById('searchResults');
    if (!q || !res) return;

    const products = await loadProducts({ search: q });
    const found = products;

    if (!found.length) {
      res.innerHTML = `<p style="color:rgba(255,255,255,.4);font-size:14px">Ничего не найдено</p>`;
      return;
    }
    res.innerHTML = found.map(p => {
      const img = p.image ? `background-image:url('${p.image}');background-size:cover;background-position:center` : '';
      return `<div class="search-result-item" onclick="goToProduct(${p.id});closeSearch()">
        <div class="search-result-img" style="${img}"></div>
        <span class="search-result-name">${p.name}</span>
        <span class="search-result-price">${p.price.toLocaleString('ru')} с</span>
      </div>`;
    }).join('');
  }, 400);
});

/* ─── RENDER PRODUCT CARD ─────────────────────────────────────── */
function renderProducts(products, containerId) {
  const el = document.getElementById(containerId);
  if (!el) return;
  if (!products || !products.length) {
    el.innerHTML = `<div class="empty-state" style="grid-column:1/-1">
      <div class="empty-state__icon">📦</div>
      <div class="empty-state__title">Товары не найдены</div>
      <div class="empty-state__text">Попробуй изменить фильтры</div>
    </div>`;
    return;
  }
  el.innerHTML = products.map(p => {
    const imgStyle = p.image ? `background-image:url('${p.image}');background-size:cover;background-position:center` : '';
    const badge = p.badge === 'sale'
      ? `<span class="product-card__badge product-card__badge--sale">Sale</span>`
      : p.badge === 'new'
      ? `<span class="product-card__badge product-card__badge--new">Новинка</span>`
      : '';
    const oldPrice = p.oldPrice
      ? `<span class="product-card__old-price">${p.oldPrice.toLocaleString('ru')} с</span>`
      : '';
    return `
    <div class="product-card" onclick="goToProduct(${p.id})">
      <div class="product-card__img-wrap">
        <div class="product-card__img" style="${imgStyle}"></div>
        ${badge}
        <button class="product-card__add" onclick="event.stopPropagation();quickAdd(${p.id})" aria-label="В корзину">+</button>
      </div>
      <div class="product-card__info">
        <div class="product-card__name">${p.name}</div>
        <div class="product-card__price-row">
          <span class="product-card__price">${p.price.toLocaleString('ru')} с</span>
          ${oldPrice}
        </div>
      </div>
    </div>`;
  }).join('');
}

function goToProduct(id) {
  window.location.href = `product.html?id=${id}`;
}

// Быстрое добавление из каталога/главной.
// ИСПРАВЛЕНО: раньше эта функция всегда отправляла size:'' и товар с размерной
// сеткой мог оказаться в корзине без выбранного размера. Теперь перед добавлением
// проверяем карту размеров товара (_productSizeMap, заполняется в loadProducts):
//  - если у товара несколько размеров — размер обязателен, добавление с кнопки "+"
//    блокируется, пользователя перекидывает на страницу товара для выбора размера;
//  - если размер один — подставляем его автоматически (не нужно ничего спрашивать);
//  - если размеров нет вообще — добавляем как раньше, с пустым size.
function quickAdd(productId) {
  const sizes = window._productSizeMap ? (window._productSizeMap[productId] || []) : [];

  if (sizes.length > 1) {
    showToast('Выберите размер на странице товара', 'error');
    goToProduct(productId);
    return;
  }

  const size = sizes.length === 1 ? sizes[0] : '';
  Cart.add(productId, size);
}

/* ─── HEADER & INIT ──────────────────────────────────────────── */
document.addEventListener('DOMContentLoaded', () => {
  Cart.sync();
  Auth.updateUI();

  const catBtn  = document.getElementById('catBtn');
  const catDrop = document.getElementById('catDropdown');
  if (catBtn && catDrop) {
    catBtn.addEventListener('click', e => { e.preventDefault(); catDrop.classList.toggle('open'); });
    document.addEventListener('click', e => {
      if (!catBtn.contains(e.target) && !catDrop.contains(e.target)) catDrop.classList.remove('open');
    });
  }

  const burger = document.getElementById('burger');
  const nav    = document.getElementById('nav');
  if (burger && nav) {
    burger.addEventListener('click', () => {
      nav.style.display = nav.style.display === 'flex' ? 'none' : 'flex';
    });
  }

  // document.querySelectorAll('.accordion-btn').forEach(btn => {
  //   btn.addEventListener('click', () => btn.closest('.accordion-item').classList.toggle('open'));
  // });

  document.querySelectorAll('.nav__link').forEach(link => {
    link.addEventListener('click', () => {
      if (window.innerWidth <= 768) {
        setTimeout(() => {
          nav.style.display = 'none';
        }, 10);
      }
    });
  });

  window.addEventListener('scroll', () => {
    const h = document.getElementById('header');
    if (h) h.style.background = window.scrollY > 20 ? 'rgba(13,13,13,.98)' : 'var(--black)';
  });
});

/* ─── TOAST ───────────────────────────────────────────────────── */
let toastTimer;
function showToast(msg, type = 'success') {
  let t = document.querySelector('.toast');
  if (!t) { t = document.createElement('div'); t.className = 'toast'; document.body.appendChild(t); }
  t.textContent = msg;
  t.className = `toast toast--${type} show`;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.remove('show'), 3000);
}

/* ─── UTILITY FOR ADMIN (Конвертация Base64 в Blob) ──────────── */
function dataURLtoBlob(dataURL) {
  const parts = dataURL.split(',');
  const mime = parts[0].match(/:(.*?);/)[1];
  const bstr = atob(parts[1]);
  let n = bstr.length;
  const u8arr = new Uint8Array(n);
  while (n--) { u8arr[n] = bstr.charCodeAt(n); }
  return new Blob([u8arr], { type: mime });
}