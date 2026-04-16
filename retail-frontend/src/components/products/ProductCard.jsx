export default function ProductCard({ product, onAdd }) 
{
  return (
    <div style={{ border: "1px solid #ccc", padding: 10 }}>
      <h3>{product.name}</h3>
      <p>{product.description}</p>
      <button onClick={() => onAdd(product)}>Add to Cart</button>
    </div>
  );
}