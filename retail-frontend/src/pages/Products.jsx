import { useContext, useEffect, useState } from "react";
import { CartContext } from "../context/CartProvider";
import { getProducts } from "../api/services";

export default function Products() {
  const [products, setProducts] = useState([]);
  const { addToCart } = useContext(CartContext);

  useEffect(() => {
    getProducts().then(res => setProducts(res.data?.data || []));
  }, []);

  const styles = {
    container: {
      padding: "30px",
      background: "linear-gradient(135deg, #667eea, #764ba2)",
      minHeight: "100vh",
      color: "white"
    },
    grid: {
      display: "grid",
      gridTemplateColumns: "repeat(auto-fit, minmax(250px, 1fr))",
      gap: "20px"
    },
    card: {
      background: "white",
      color: "#333",
      padding: "20px",
      borderRadius: "12px",
      boxShadow: "0 8px 20px rgba(0,0,0,0.3)"
    },
    button: {
      marginTop: "10px",
      padding: "10px",
      border: "none",
      background: "linear-gradient(90deg, #ff7e5f, #feb47b)",
      color: "white",
      borderRadius: "8px",
      cursor: "pointer"
    }
  };

  return (
    <div style={styles.container}>
      <h2>🛍️ Products</h2>

      <div style={styles.grid}>
        {products.map(p => (
          <div key={p.id || p.productId} style={styles.card}>
            <h3>{p.productName || p.name}</h3>
            <p>{p.description}</p>
            <p><strong>${p.price}</strong></p>

            <button
              style={styles.button}
              onClick={() => addToCart(p)}
            >
              Add to Cart
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}