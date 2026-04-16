import { useNavigate } from "react-router-dom";

export default function Home() {
  const navigate = useNavigate();

  const styles = {
    hero: {
      height: "80vh",
      display: "flex",
      flexDirection: "column",
      justifyContent: "center",
      alignItems: "center",
      background: "linear-gradient(135deg, #ff7e5f, #6a11cb)",
      color: "white"
    },
    button: {
      marginTop: "20px",
      padding: "12px 20px",
      background: "white",
      color: "#6a11cb",
      border: "none",
      borderRadius: "8px",
      cursor: "pointer"
    }
  };

  return (
    <div style={styles.hero}>
      <h1>🛒 Welcome to Retail Shop</h1>
      <p>Order Food Easily</p>

      {/* ✅ Redirect to products */}
      <button
        style={styles.button}
        onClick={() => navigate("/products")}
      >
        Start Shopping
      </button>
    </div>
  );
}