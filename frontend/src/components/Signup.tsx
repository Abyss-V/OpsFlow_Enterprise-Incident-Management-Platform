import { API_BASE_URL } from "../config"
import type { FormEvent } from "react"
import { useEffect, useState } from 'react'
import '../App.css'
import { useNavigate } from 'react-router-dom'
import { useAuth } from './useAuth'
import { readApiError } from './utils/apiError'
const Signup = () => {
    const [name,setName] = useState("")
    const [email,setEmail] = useState("")
    const [password,setPassword] = useState("")
    const [error,setError] = useState("")
    const [success,setSuccess] = useState("")
    const navigate = useNavigate()
    const {logout} = useAuth();
    const handlesubmit = async (e:FormEvent<HTMLFormElement>)=>
        {

            e.preventDefault()
            if(name.trim().length < 3)
            {
                    setError("name must have atleast 3 characters")
                    return;
            }
        
            if(password.trim().length < 8)
            {
                        setError("Password must have atleast 8 characters")
                        return;
            }
            const requestOptions = 
            {
                method:'POST',
                headers:{'Content-Type':'application/json'},
                body:JSON.stringify({name:name,email:email,password:password})
            }
            try
            {
            const data = await fetch(`${API_BASE_URL}/api/auth/signup`,requestOptions)
            if(data.status==401)
                {
                  logout()
                  navigate("/")
                  return;
                }
            if(data.ok)
            {
                setSuccess("user has been registered , redirecting to login page...")
                setTimeout(()=>navigate("/"),2000)
            }
            else
            {
                                const message = await readApiError(data)

                                               setError(message)

                
            }
        }catch
        {
            setError("something wrong with the server")
        }
        

        }
    useEffect(()=>
    {
        const timer = setTimeout(() => {
            setError("")
            }, 2000);
        
        return () => clearTimeout(timer);
    
    },[error])
    useEffect(()=>
        {
            const timer = setTimeout(() => {
                setSuccess("")
                }, 2000);
            
            return () => clearTimeout(timer);
        
        },[success])
  return (
    <section className='flex flex-col text-center justify-center items-center gap-10 min-h-screen '>
    <h1 className='text-3xl font-bold text-blue-500'>Signup</h1>
    <form className='flex flex-col text-white   w-full max-w-md rounded-xl px-10 py-10 text-center justify-center items-center gap-4 bg-slate-900' onSubmit={(e)=>{handlesubmit(e)}}>
        <h2  className='text-xl'>Name:</h2>
        <input className='bg-white rounded-sm  w-full py-1.5 outline-none text-black  border border-slate-300 focus:ring-2 focus:ring-blue-500' value={name} onChange={(e)=>setName(e.target.value)} type='text' required/>
        <h2  className='text-xl'>Email:</h2>
        <input className='bg-white rounded-sm  w-full py-1.5 outline-none text-black border border-slate-300 focus:ring-2 focus:ring-blue-500' value={email} onChange={(e)=>setEmail(e.target.value)} type='email' required/>
        <h2  className='text-xl'>Password:</h2>
        <input className='bg-white rounded-sm  w-full py-1.5 outline-none text-black border border-slate-300 focus:ring-2 focus:ring-blue-500' value={password} onChange={(e)=>setPassword(e.target.value)} type='password' required/>
        <button className='block px-7 py-3 rounded-lg cursor-pointer bg-white  text-blue-500 hover:bg-blue-500 hover:text-white' type='submit'>Signup</button>
        <a className='block px-4 py-3 rounded-lg cursor-pointer hover:bg-slate-700' onClick={()=>navigate("/")}>Login</a>

    </form>
    {error!=""&&<h3 className='text-center text-red-500'>{error}</h3>}
    {success&&<h3 className='text-center text-green-500' >{success}</h3>}
    </section>
  )
}

export default Signup