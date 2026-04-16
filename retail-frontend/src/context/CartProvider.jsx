import { createContext, useState, useEffect } from "react";
import { getCart, addToCartApi, removeCartItemApi, updateCartItemApi, clearCartApi } from "../api/services";

export const CartContext = createContext();

export const CartProvider = ({ children }) => {
  const [cart, setCart] = useState([]);

  useEffect(() => {
    fetchCart();
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const fetchCart = async () => {
    try {
      if (localStorage.getItem("token")) {
        const res = await getCart();
        setCart(res.data?.data?.cartItems || []);
      }
    } catch (err) {
      console.error("Fetch cart error", err);
    }
  };

  const addToCart = async (product) => {
    try {
      await addToCartApi({ productId: product.id, quantity: 1 });
      fetchCart();
    } catch(err) {
      console.error("Add to cart error", err);
    }
  };

  const removeFromCart = async (productId) => {
    try {
      await removeCartItemApi(productId);
      fetchCart();
    } catch(err) {
      console.error(err);
    }
  };

  const increaseQty = async (productId) => {
    const item = cart.find(c => c.product.id === productId);
    if(item) {
      try {
         await updateCartItemApi(productId, item.quantity + 1);
         fetchCart();
      } catch(err) { console.error(err); }
    }
  };

  const decreaseQty = async (productId) => {
    const item = cart.find(c => c.product.id === productId);
    if (item && item.quantity > 1) {
      try {
         await updateCartItemApi(productId, item.quantity - 1);
         fetchCart();
      } catch(err) { console.error(err); }
    }
  };

  const clearCart = async () => {
    try {
       await clearCartApi();
       fetchCart();
    } catch(err) { console.error(err); }
  };

  return (
    <CartContext.Provider
      value={{
        cart,
        fetchCart,
        addToCart,
        removeFromCart,
        increaseQty,
        decreaseQty,
        clearCart
      }}
    >
      {children}
    </CartContext.Provider>
  );
};