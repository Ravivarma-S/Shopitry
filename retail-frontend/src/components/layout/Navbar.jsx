import { Link, useNavigate } from "react-router-dom";
import { useContext } from "react";
import { AuthContext } from "../../context/authContext";

export default function Navbar() {
  const { logout } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <nav>
      <Link to="/home">Home</Link>
      <Link to="/products">Products</Link>
      <Link to="/cart">Cart</Link>

      <button onClick={handleLogout} className="logout-btn">
        Logout
      </button>
    </nav>
  );
}