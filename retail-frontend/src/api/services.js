import api from "./axiosInstance";

export const registerUser = (data) => api.post("auth/register", data);
export const loginUser = (data) => api.post("auth/login", data);
export const getProducts = () => api.get("/products");
// Cart APIs
export const getCart = () => api.get("/cart");
export const addToCartApi = (data) => api.post("/cart/add", data);
export const updateCartItemApi = (productId, qty) => api.put(`/cart/update/${productId}?quantity=${qty}`);
export const removeCartItemApi = (productId) => api.delete(`/cart/remove/${productId}`);
export const clearCartApi = () => api.delete("/cart/clear");
// Orders
export const checkoutApi = (shippingAddress) => api.post(`/orders/checkout?shippingAddress=${shippingAddress}`);
