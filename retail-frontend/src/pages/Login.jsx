import { useState, useContext } from "react";
import { useNavigate } from "react-router-dom";
import { AuthContext } from "../context/authContext";
import { loginUser, registerUser } from "../api/services";

export default function Login() {
  const [isLogin, setIsLogin] = useState(true);

  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");

  const { login } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleSubmit = async () => {
    try {
      if (isLogin) {
        const res = await loginUser({ username, password });
        if (res.data?.data?.token) {
          login(res.data.data.token);
          navigate("/home");
        } else {
          alert("Invalid username or password");
        }
      } else {
        await registerUser({ username: name, email, password });
        alert(`Registered Successfully!\nPlease login.`);
        setIsLogin(true);
        setName("");
        setEmail("");
        setUsername("");
        setPassword("");
      }
    } catch (err) {
      console.error(err);
      alert("Error: " + (err.response?.data?.message || err.message));
    }
  };

  return (
    <div style={styles.container}>
      <div style={styles.box}>
        <h1 style={styles.title}>🛒 Retail Shop</h1>
        <p style={styles.tagline}>Fresh Food • Fast Delivery • Best Prices</p>

        <h2>{isLogin ? "Login" : "Register"}</h2>

        {!isLogin && (
          <input
            style={styles.input}
            placeholder="Enter Name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
          />
        )}

        {isLogin ? (
          <input
            style={styles.input}
            placeholder="Enter Username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />
        ) : (
          <input
            style={styles.input}
            placeholder="Enter Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        )}

        <input
          style={styles.input}
          type="password"
          placeholder="Enter Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />

        <button style={styles.button} onClick={handleSubmit}>
          {isLogin ? "Login" : "Register"}
        </button>

        <p
          style={styles.toggle}
          onClick={() => setIsLogin(!isLogin)}
        >
          {isLogin
            ? "Don't have an account? Register"
            : "Already have an account? Login"}
        </p>

       
      </div>
    </div>
  );
}

const styles = {
  container: {
    height: "100vh",
    display: "flex",
    justifyContent: "center",
    alignItems: "center",
    background: "linear-gradient(135deg, #667eea, #764ba2)"
  },
  box: {
    background: "white",
    padding: "30px",
    width: "350px",
    borderRadius: "15px",
    boxShadow: "0 10px 25px rgba(0,0,0,0.3)",
    textAlign: "center"
  },
  title: {
    color: "#6a11cb",
    marginBottom: "5px"
  },
  tagline: {
    fontSize: "12px",
    marginBottom: "15px"
  },
  input: {
    width: "100%",
    padding: "10px",
    margin: "10px 0",
    borderRadius: "8px",
    border: "1px solid #ccc"
  },
  button: {
    width: "100%",
    padding: "10px",
    background: "#6a11cb",
    color: "white",
    border: "none",
    borderRadius: "8px",
    cursor: "pointer"
  },
  toggle: {
    marginTop: "10px",
    color: "#6a11cb",
    cursor: "pointer"
  }
};