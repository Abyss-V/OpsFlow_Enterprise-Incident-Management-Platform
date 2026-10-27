import { useEffect, useState } from 'react'
import '../App.css'
import { useNavigate } from 'react-router-dom'
import { useAuth } from './AuthContext'
import { readApiError } from './utils/apiError'
const Signup = () => {
    const [name,setName] = useState("")
    const [email,setEmail] = useState("")
    const [password,setPassword] = useState("")
    const [error,setError] = useState("")
    const [success,setSuccess] = useState("")
    const navigate = useNavigate()
    const {logout} = useAuth();
    const handlesubmit = async (e:any)=>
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
            const data = await fetch("http://localhost:8080/api/auth/signup",requestOptions)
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
        }catch(err:any)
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
    <section className='signup-container'>
    <h1 className='signup-title'>Signup</h1>
    <form className='signup-form' onSubmit={(e)=>{handlesubmit(e)}}>
        <h2>Name:</h2>
        <input value={name} onChange={(e)=>setName(e.target.value)} type='text' required/>
        <h2>Email:</h2>
        <input value={email} onChange={(e)=>setEmail(e.target.value)} type='email' required/>
        <h2>Password:</h2>
        <input value={password} onChange={(e)=>setPassword(e.target.value)} type='password' required/>
        <button type='submit'>signup</button>
        <a className="login-btn" onClick={()=>navigate("/")}>Login</a>

    </form>
    {error!=""&&<h3 className='error'>{error}</h3>}
    {success&&<h3 className='success' style={{width:"200px",margin:"0 auto"}}>{success}</h3>}
    </section>
  )
}

export default Signup