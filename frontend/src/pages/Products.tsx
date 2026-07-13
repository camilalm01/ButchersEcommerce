import {useEffect,useState} from 'react';
import {api} from '../api/http';
import {useAuth} from '../auth/AuthContext';

type Product={sku:string;name:string;description?:string;price:number;available:boolean};
type PageResponse<T>={content:T[];page?:number;size?:number;totalElements?:number;totalPages?:number};

export default function Products(){
  const[products,setProducts]=useState<Product[]>([]);
  const[error,setError]=useState('');
  const auth=useAuth();

  useEffect(()=>{
    api<PageResponse<Product>|Product[]>('/products?page=0&size=20')
      .then(response=>setProducts(Array.isArray(response)?response:response.content??[]))
      .catch(x=>setError(x instanceof Error?x.message:String(x)));
  },[]);

  return <main>
    <header><h1>Productos</h1><button onClick={()=>auth.logout()}>Cerrar sesión</button></header>
    {error&&<p className="error">{error}</p>}
    <section className="grid">
      {products.map(product=><article className="card" key={product.sku}>
        <h2>{product.name}</h2><p>{product.description}</p>
        <strong>${Number(product.price).toFixed(2)}</strong>
        {!product.available&&<small>No disponible</small>}
      </article>)}
    </section>
  </main>;
}
