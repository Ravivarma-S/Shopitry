import { useContext, useState } from "react";
import { CartContext } from "../context/CartProvider";
import { checkoutApi } from "../api/services";

export default function Cart() {
  const { cart, removeFromCart, clearCart } = useContext(CartContext);
  const [address, setAddress] = useState("");

  const styles = {
    container: {
      padding: "30px",
      background: "linear-gradient(135deg, #ff7e5f, #feb47b)",
      minHeight: "100vh"
    },
    item: {
      background: "white",
      padding: "15px",
      marginBottom: "10px",
      borderRadius: "10px",
      boxShadow: "0 5px 10px rgba(0,0,0,0.3)"
    },
    button: {
      marginTop: "10px",
      padding: "8px 12px",
      border: "none",
      background: "#ff4d4d",
      color: "white",
      borderRadius: "6px",
      cursor: "pointer"
    },
    orderBtn: {
      padding: "12px",
      background: "green",
      color: "white",
      border: "none",
      borderRadius: "8px",
      cursor: "pointer",
      width: "100%"
    },
    input: {
      padding: "10px",
      width: "100%",
      marginBottom: "10px",
      borderRadius: "8px",
      border: "1px solid #ccc"
    },
    checkoutBox: {
      background: "white",
      padding: "20px",
      marginTop: "20px",
      borderRadius: "10px",
      boxShadow: "0 5px 10px rgba(0,0,0,0.3)"
    }
  };

  const handleOrder = async () => {
    if (!address) {
      alert("Please enter a shipping address.");
      return;
    }
    try {
      await checkoutApi(address);
      alert("✅ Order placed successfully!");
      clearCart();
    } catch (err) {
      alert("Failed to place order: " + (err.response?.data?.message || err.message));
    }
  };

  return (
    <div style={styles.container}>
      <h2>🛒 Your Cart</h2>

      {cart.length === 0 ? (
        <p>No items in cart</p>
      ) : (
        cart.map((item) => (
          <div key={item.id} style={styles.item}>
            <h3>{item.product?.productName || item.product?.name}</h3>
            <p>Quantity: {item.quantity}</p>
            <p>Price: ${item.priceAtTime || item.product?.price}</p>
            <button
              style={styles.button}
              onClick={() => removeFromCart(item.product.id)}
            >
              Remove
            </button>
          </div>
        ))
      )}

      {cart.length > 0 && (
        <div style={styles.checkoutBox}>
          <h3>Checkout</h3>
          <input
            style={styles.input}
            placeholder="Enter shipping address..."
            value={address}
            onChange={(e) => setAddress(e.target.value)}
          />
          <button style={styles.orderBtn} onClick={handleOrder}>
            Place Order
          </button>
        </div>
      )}
    </div>
  );
}