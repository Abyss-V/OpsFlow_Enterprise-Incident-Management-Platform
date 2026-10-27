import '../App.css'
import { useEffect, useState } from 'react'
import { useAuth } from './AuthContext'
import {  useNavigate } from 'react-router-dom'
import { readApiError } from './utils/apiError'
import "./Signup"

const Login = () => {

    const [email,setEmail] = useState("")
    const [password,setPassword] = useState("")
    const [error,setError] = useState("")
    const {login} = useAuth();
    const navigate = useNavigate();
    const handlesubmit = async(e:any)=>
        {

            e.preventDefault()
      
            if(password.trim().length < 8)
            {
                        setError("Password must have atleast 8 characters")
                        return;
            }
            const requestOptions = 
            {
                method:'POST',
                headers:{'Content-Type':'application/json'},
                body:JSON.stringify({email:email,password:password})
            }
            try
            {
            const data = await fetch("http://localhost:8080/api/auth/login",requestOptions)
        
            if(data.ok)
            {
                const token = await data.text()
                
                login(token)
                const requestOptions = 
                {
                    method:'GET',
                    headers:
                    {
                        'Content-Type':'application/json',
                        Authorization:`Bearer ${token}`
                    }
                }
                const res = await fetch("http://localhost:8080/api/users/profile",requestOptions)
                if(res.ok)
                {
                    const profile = await res.json()
                    if(profile.role == "PLATFORMADMIN")
                    {
            
                    navigate("/adminpanel")
                    }
                }
                else
            {
         
                     const message = await readApiError(res)
                    setError(message)
                
            }
            }
            
       
        }catch(err:any)
        {
            setError("Something Wrong with server")
            return;
        }
        

        }
        useEffect(()=>
          {
              const timer = setTimeout(() => {
                  setError("")
                  }, 2000);
              
              return () => clearTimeout(timer);
          
          },[error])
        
  return (
    <section className='login-container'>
        <h1 className='login-title'>Login</h1>
        <form className='login-form' onSubmit={(e)=>handlesubmit(e)}>
            <h2>Email:</h2>
            <input value={email} onChange={(e)=>setEmail(e.target.value)}  type='email' required/>
            <h2>Password:</h2>
            <input value={password} onChange={(e)=>setPassword(e.target.value)}  type='password' required/>
            <button type='submit'>Login</button>
            <a className="signup-btn"onClick={()=>navigate("/signup")}>Signup</a>
        </form>
        {error!=""&&<h3 className='error'>{error}</h3>}

    </section>
  )
}

export default Login