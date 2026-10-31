import type { FormEvent } from "react"
import '../App.css'
import { useEffect, useState } from 'react'
import { useAuth } from './useAuth'
import {  useNavigate } from 'react-router-dom'
import { readApiError } from './utils/apiError'
import "./Signup"
import { API_BASE_URL } from "../config"

const Login = () => {

    const [email,setEmail] = useState("")
    const [password,setPassword] = useState("")
    const [error,setError] = useState("")
    const {login} = useAuth();
    const navigate = useNavigate();
    const handlesubmit = async(e:FormEvent<HTMLFormElement>)=>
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
            const data = await fetch(`${API_BASE_URL}/api/auth/login`,requestOptions)
        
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
                const res = await fetch(`${API_BASE_URL}/api/users/profile`,requestOptions)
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
                else
            {
         
                     const message = await readApiError(data)
                    setError(message)
                
            }
            
            
       
        }catch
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
    <section  className='flex flex-col text-center justify-center items-center gap-10 min-h-screen items-center'>
        <h1 className='text-3xl font-bold text-blue-500'>Login</h1>
        <form className='flex flex-col text-white w-full max-w-md  rounded-xl px-10 py-10 text-center justify-center items-center gap-10 bg-slate-900' onSubmit={(e)=>handlesubmit(e)}>
            <h2 className='text-xl'>Email:</h2>
            <input className='bg-white rounded-sm  w-full py-1.5 outline-none text-black border border-slate-300 focus:ring-2 focus:ring-blue-500'  value={email} onChange={(e)=>setEmail(e.target.value)}  type='email' required/>
            <h2 className='text-xl'>Password:</h2>
            <input className='bg-white rounded-sm  w-full py-1.5 outline-none text-black border border-slate-300 focus:ring-2 focus:ring-blue-500' value={password} onChange={(e)=>setPassword(e.target.value)}  type='password' required/>
            <button className='block px-7 py-3 rounded-lg cursor-pointer bg-white  text-blue-500 hover:bg-blue-500 hover:text-white' type='submit'>Login</button>
            <a  className='block px-4 py-3 rounded-lg cursor-pointer hover:bg-slate-700' onClick={()=>navigate("/signup")}>Signup</a>
        </form>
        {error!=""&&<h3 className='text-center text-red-500'>{error}</h3>}
    

    </section>
  )
}

export default Login