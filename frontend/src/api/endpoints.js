import api from './api';

export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  getProfile: () => api.get('/auth/profile'),
  updateProfile: (data) => api.put('/auth/profile', data),
};

export const restaurantAPI = {
  getAll: (params) => api.get('/restaurants', { params }),
  search: (query, page, size) => api.get('/restaurants/search', { params: { q: query, page, size } }),
  getById: (id) => api.get(`/restaurants/${id}`),
  getByCuisine: (cuisine, page, size) => api.get(`/restaurants/cuisine/${cuisine}`, { params: { page, size } }),
  getByPriceRange: (priceRange, page, size) => api.get(`/restaurants/price/${priceRange}`, { params: { page, size } }),
  getCuisines: () => api.get('/restaurants/cuisines'),
  getCities: () => api.get('/restaurants/cities'),
};

export const menuAPI = {
  getRestaurantMenu: (restaurantId) => api.get(`/menu/restaurant/${restaurantId}`),
  getCategories: (restaurantId) => api.get(`/menu/categories/${restaurantId}`),
};

export const cartAPI = {
  getCart: () => api.get('/cart'),
  addItem: (data) => api.post('/cart/items', data),
  updateItem: (itemId, data) => api.put(`/cart/items/${itemId}`, data),
  removeItem: (itemId) => api.delete(`/cart/items/${itemId}`),
  clearCart: () => api.delete('/cart'),
};

export const orderAPI = {
  create: (data) => api.post('/orders', data),
  getAll: (page, size) => api.get('/orders', { params: { page, size } }),
  getAllOrders: () => api.get('/orders/all'),
  getById: (orderId) => api.get(`/orders/${orderId}`),
  cancel: (orderId) => api.put(`/orders/${orderId}/cancel`),
  updateStatus: (orderId, status) => api.put(`/orders/${orderId}/status`, null, { params: { status } }),
};

export const addressAPI = {
  getAll: () => api.get('/addresses'),
  create: (data) => api.post('/addresses', data),
  update: (id, data) => api.put(`/addresses/${id}`, data),
  delete: (id) => api.delete(`/addresses/${id}`),
};

export const promoAPI = {
  validate: (code, orderAmount) => api.post('/promo/validate', { code, orderAmount }),
};

export const reviewAPI = {
  create: (orderId, data) => api.post(`/reviews/order/${orderId}`, data),
  getByRestaurant: (restaurantId, page, size) => api.get(`/reviews/restaurant/${restaurantId}`, { params: { page, size } }),
};
