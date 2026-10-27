
import Navbar from './Navbar'
import Footer from './Footer'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from './AuthContext'
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
const Profile = ({profile}:{profile:ProfileType}) => {
  const [name,setName] = useState("")
  const [profileState,setProfileState] = useState(profile)
  const [email,setEmail] = useState("")
  const [password,setPassword] = useState("")
  const navigate = useNavigate()
  const {logout,token} = useAuth()
  const [error,setError] = useState("")
  const [success,setSuccess] = useState("")
  const handleeditprofile = async(e)=>
    {
      e.preventDefault()
      // if(name.trim().length < 3)
      //   {
      //           setError("name must have atleast 3 characters")
      //           return;
      //   }
      //   if(!email.match(/^[a-zA-Z0-9]+@[a-zA-Z0-9]+\.[A-Za-z]+$/))
      //   {
      //               setError("Invalid Email")
      //               return;
      //   }
      //   if(password.trim().length < 8)
      //   {
      //               setError("Password must have atleast 8 characters")
      //               return;
      //   }
        const requestOptions = 
        {
            method:'PUT',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
            body:JSON.stringify({name:name,email:email,password:password})
        }
        try
            {
            const res = await fetch(`http://localhost:8080/api/users/${profile.id}`,requestOptions)
            if(res.status==401)
                {
                  logout()
                  navigate("/")
                  return;
                }
            if(res.ok)
            {
              
                const dataJson = await res.json();
                setProfileState(dataJson)
                setSuccess("profile has been edited")
                if(email && email!=profile.email)
                  {
                        logout()
                  }
            }
            else
            {
                const message = await readApiError(res)
                            setError(message)

            }
        }catch(err:any)
        {
    
            setError("something wrong with the server")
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
      useEffect(()=>
        {
            const timer = setTimeout(() => {
                setSuccess("")
                }, 2000);
            
            return () => clearTimeout(timer);
        
        },[success])
  return (
    <>
    <Navbar profile={profile}/>
    <section className='ml-64 min-h-screen bg-slate-50 space-y-6 p-8'>
        <h1 className='text-2xl font-bold text-slate-800'>Profile</h1>
        <div className='rounded-lg bg-white min-w-0 text-sm space-y-4 p-4 shadow-sm border border-slate-200 text-slate-700 [&_span]:font-semibold [&_span]:text-slate-500'>
                <h2><span>Name:</span> {profileState.name}</h2>
                <h2><span>Email:</span> {profileState.email}</h2>
                <h2><span>Role:</span> {profileState.role}</h2>
                <h2><span>Workspace:</span> {profileState.workspace==null? "No workspace" : profileState.workspace}</h2>
                <h2><span>Team:</span> {profileState.team==null?"No team":profileState.team}</h2>
                <h2><span>Verified:</span> {profileState.workspace==null?"unjoined":profileState.verified?"Verified":"Unverified"}</h2>
                <h2><span>CreatedAt:</span> {profileState.createdAt}</h2>
        </div>
        <div className='space-y-4'>
          <h1 className='text-2xl font-bold text-slate-800'>Edit Profile</h1>
          <div className='mt-4' >
            <form className='rounded-lg text-sm  border border-slate-200 shadow-sm p-4 bg-white max-w-2xl space-y-3 text-slate-700' onSubmit={(e)=>{handleeditprofile(e)}}>
              <h3 className="text-sm font-medium text-slate-700">Name:</h3>
              <input className='w-full rounded-lg border border-slate-300 px-3 py-2 text-slate-700 focus:ring-1 focus:ring-blue-700 outline-none' value={name} onChange={(e)=>setName(e.target.value)} type='text'/>
              <h3 className="text-sm font-medium text-slate-700">Email:</h3>
              <input className='w-full rounded-lg border border-slate-300 px-3 py-2 text-slate-700 focus:ring-1 focus:ring-blue-700 outline-none' value={email} onChange={(e)=>setEmail(e.target.value)}  type='email'/>
              <h3 className="text-sm font-medium text-slate-700">Password:</h3>
              <input  className='w-full rounded-lg border border-slate-300 px-3 py-2 text-slate-700 focus:ring-1 focus:ring-blue-700 outline-none' value={password} onChange={(e)=>setPassword(e.target.value)}  type='password'/>
              {error!=""&&<h3 className='text-center text-red-500'>{error}</h3>}
              {success!=""&&<h3 className='text-center text-green-500'>{success}</h3>}
              <button className="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm font-medium hover:bg-blue-700 cursor-pointer">Edit</button>
            </form>
          </div>
        </div>
    </section>
    
    </>
  )
}

export default Profile