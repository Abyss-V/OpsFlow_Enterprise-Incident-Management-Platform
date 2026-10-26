
import Navbar from './Navbar'
import Footer from './Footer'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from './AuthContext'
import type { ProfileType } from './ProfileType'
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
                const errorData = await res.json();
         
                throw new Error(errorData.message || "Something Wrong" )
                
            }
        }catch(err:any)
        {
    
            setError("something wrong with editing profile")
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
    <section className='profile-container'>
        <h1>Profile</h1>
        <div className='profile-infos'>
                <h2><span>Name:</span> {profileState.name}</h2>
                <h2><span>Email:</span> {profileState.email}</h2>
                <h2><span>Role:</span> {profileState.role}</h2>
                <h2><span>Workspace:</span> {profileState.workspace==null? "No workspace" : profileState.workspace}</h2>
                <h2><span>Team:</span> {profileState.team==null?"No team":profileState.team}</h2>
                <h2><span>Verified:</span> {profileState.workspace==null?"unjoined":profileState.verified?"Verified":"Unverified"}</h2>
                <h2><span>CreatedAt:</span> {profileState.createdAt}</h2>
        </div>
        <div className='edit-profile'>
          <h1>Edit Profile</h1>
          <div>
            <form className='edit-profile-form' onSubmit={(e)=>{handleeditprofile(e)}}>
              <h3>Name:</h3>
              <input value={name} onChange={(e)=>setName(e.target.value)} type='text'/>
              <h3>Email:</h3>
              <input value={email} onChange={(e)=>setEmail(e.target.value)}  type='email'/>
              <h3>Password:</h3>
              <input value={password} onChange={(e)=>setPassword(e.target.value)}  type='password'/>
              {error!=""&&<h3 className='error'>{error}</h3>}
              {success!=""&&<h3 className='success'>{success}</h3>}
              <button>Edit</button>
            </form>
          </div>
        </div>
    </section>
    <Footer profile={profile}/>
    </>
  )
}

export default Profile