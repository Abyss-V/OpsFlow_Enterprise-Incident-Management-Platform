import type { FormEvent } from "react"
import { useEffect, useState } from 'react'
import Navbar from './Navbar'

import { useAuth } from './useAuth'
import Workspace from './Workspace'
import { useNavigate } from 'react-router-dom'
import User from './User'
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
import type { WorkspaceType } from './WorkspaceType'
import { API_BASE_URL } from "../config"


const AdminPanel = ({profile}:{profile:ProfileType}) => {
  const [notify,setNotify]= useState({"createWorkspace":{"error":"","success":""},"editWorkspace":{"error":"","success":""},"removeWorkspace":{"error":"","success":""},"defaultError":{"error":"","success":""}})

  const {token,isAuthenticated,logout} = useAuth();
  const [name,setName] = useState("")
  const [companyName,setCompanyName] = useState("")
  const [companyEmail,setCompanyEmail] = useState("")
  const [country,setCountry] = useState("")
  const [workspaces,setWorkspaces] = useState<Array<WorkspaceType>>([])
  const [editName,setEditName] = useState("")
  const [users,setUsers] = useState<Array<ProfileType>>([])
  const [editCompanyName,setEditCompanyName] = useState("")
  const [editCompanyEmail,setEditCompanyEmail] = useState("")
  const [editCountry,setEditCountry] = useState("")
  const [showEdit,setShowEdit] = useState("")
  const navigate = useNavigate()
  const handlecreatesubmit = async(e:FormEvent<HTMLFormElement>)=>
    {

        e.preventDefault()
        if(name.trim().length < 3 &&  name.trim() != "")
          {
            setNotify(prev=> ({...prev,createWorkspace:{"error":"workspace name must have atleast 3 characters","success":""}}))
                  
                  return;
          }
          if(companyName.trim().length < 3 && companyName.trim()!="")
          {
            setNotify(prev=> ({...prev,createWorkspace:{"error":"company name must have atleast 3 characters","success":""}}))
                    
                    return;
          }
     
        if(country.trim().length < 3 && country.trim() != "")
          {
            setNotify(prev=> ({...prev,createWorkspace:{"error":"country must have atleast 3 characters","success":""}}))
                  
                  return;
          }
        const requestOptions = 
        {
            method:'POST',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
            body:JSON.stringify({name:name,companyName:companyName,companyEmail:companyEmail,country:country})
        }
        try
        {
        const data = await fetch(`${API_BASE_URL}/api/workspaces`,requestOptions)
        if(data.status==401)
          {
            logout()
            navigate("/")
            return;
          }
        if(data.ok)
        {
            const ws = await data.json()
            setWorkspaces(prev=>[...prev,ws])
            setCompanyName("")
            setCompanyEmail("")
            setCountry("")
            setName("")
            setNotify(prev=> ({...prev,createWorkspace:{"error":"","success":"workspace has been created"}}))
        }
        else
        {
        const message = await readApiError(data)
        setNotify(prev=> ({...prev,createWorkspace:{"error":message,"success":""}}))

            
        }
    }catch(err:unknown)
    {
          console.error(err);
  setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  }));
    }
    

    }
    const handleeditsubmit = async(e:FormEvent<HTMLFormElement>,id:string)=>
      {
  
          e.preventDefault()
          if(editName.trim().length < 3 && editName.trim() != "" )
            {
              setNotify(prev=> ({...prev,editWorkspace:{"error":"workspace name must have atleast 3 characters","success":""}}))
        
                    return;
            }
            if(editCompanyName.trim().length < 3 && editCompanyName.trim() != "")
              {
                setNotify(prev=> ({...prev,editWorkspace:{"error":"company name must have atleast 3 characters","success":""}}))

                      return;
              }
      
          if(editCountry.trim().length < 3 && editCountry.trim() != "")
            {
              setNotify(prev=> ({...prev,editWorkspace:{"error":"country must have atleast 3 characters","success":""}}))

                    return;
            }
          const requestOptions = 
          {
              method:'PUT',
              headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
              body:JSON.stringify({name:editName,companyName:editCompanyName,companyEmail:editCompanyEmail,country:editCountry})
          }
          try
          {
          const data = await fetch(`${API_BASE_URL}/api/workspaces/${id}`,requestOptions)
          if(data.status==401)
            {
              logout()
              navigate("/")
              return;
            }
          if(data.ok)
          {
            const ws = await data.json()
            setWorkspaces((prev:Array<WorkspaceType>)=> prev.map((workspace:WorkspaceType)=> workspace.id == id ? ws :workspace))
            setShowEdit("")
            setEditCompanyEmail("")
            setEditCompanyName("")
            setEditCountry("")
            setEditCompanyName("")
            setNotify(prev=> ({...prev,editWorkspace:{"error":"","success":"workspace has been Edited"}}))

          }
          else
          {
        const message = await readApiError(data)
        setNotify(prev=> ({...prev,editWorkspace:{"error":message,"success":""}}))

          }
      }catch(err:unknown)
      {
          console.error(err);
  setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  })); return;
      }
      
  
      }
    const removeworkspace = async(id:string)=>
      {

       
            const requestOptions = 
        {
            method:'DELETE',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
        }
        try{
            const res = await fetch(`${API_BASE_URL}/api/workspaces/${id}`,requestOptions)
            if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
            if(res.ok)
              {
                setWorkspaces((prev:Array<WorkspaceType>)=> prev.filter((workspace:WorkspaceType)=>workspace.id != id))
              
              }
              else
                {
        
         const message = await readApiError(res)
        setNotify(prev=> ({...prev,removeWorkspace:{"error":message,"success":""}}))

                }
              }
              catch(err)
              {
                console.error(err);
  setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  }));
              }
      }
      useEffect(()=>
        {
          const getUsers = async()=>
            {
              const requestOptions = 
              {
                  method:'GET',
                  headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
              }
              try{
              const res = await fetch(`${API_BASE_URL}/api/users`,requestOptions)
            if(res.status==401)
              {
                logout()
                navigate("/")
                return;
              }
            if(res.ok)
              {
                const us = await res.json()
                setUsers(us.filter((user:ProfileType)=>user.role != "PLATFORMADMIN"))

              }
            
            else
              {
                 const message = await readApiError(res)
        setNotify(prev=> ({...prev,defaultError:{"error":message,"success":""}}))
              }
            }
            catch(err)
            {
                console.error(err);
  setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  }));
}}
            
         const getWorkspaces = async()=>
          {
            const requestOptions = 
        {
            method:'GET',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
        }
        try
        {
            const res = await fetch(`${API_BASE_URL}/api/workspaces`,requestOptions)
            if(res.status==401)
              {
                logout()
                navigate("/")
                return;
              }
            if(res.ok)
              {
                const ws = await res.json()
                setWorkspaces(ws)

              }
                 else
              {
                 const message = await readApiError(res)
        setNotify(prev=> ({...prev,defaultError:{"error":message,"success":""}}))
              }}
            catch(err)
            {
         console.error(err);
  setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  }));
            }
          }
          getWorkspaces()
          getUsers()
        // Intentionally run on mount using initial values.
        // eslint-disable-next-line react-hooks/exhaustive-deps
        },[])
        useEffect(()=>
          {
            if(isAuthenticated == false)
              {
                logout()
                navigate("/")
                return;
              }
          // Intentionally rerun only when the listed dependencies change.
          // eslint-disable-next-line react-hooks/exhaustive-deps
          },[isAuthenticated])
          useEffect(()=>
            {
                const timer = setTimeout(() => {
                  setNotify({"createWorkspace":{"error":"","success":""},"editWorkspace":{"error":"","success":""},"removeWorkspace":{"error":"","success":""},"defaultError":{"error":"","success":""}})
                    }, 2000);
                
                return () => clearTimeout(timer);
            
            },[notify])
           
  return (
    <>
    <Navbar profile={profile}/>
    <section className='ml-64 p-8 min-h-screen bg-slate-50 space-y-6'>
      <h1 className='text-2xl font-bold text-slate-900'>Admin Panel</h1>
      <div className='bg-white rounded-xl border border-slate-200 shadow-sm p-6'>
        <h1 className='text-xl font-semibold text-slate-800 mb-5'>Create Workspace</h1>
        <form className='max-w-2xl space-y-4' onSubmit={(e)=>handlecreatesubmit(e)}>
          <div >
          <h3 className="text-sm font-medium text-slate-700">Name:</h3>
          <input className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500" onChange={(e)=>setName(e.target.value)} value={name} required type='text'/>
          </div>
          <div>
          <h3 className="text-sm font-medium text-slate-700">Company Name:</h3>
          <input className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500" onChange={(e)=>setCompanyName(e.target.value)} value={companyName}  required  type='text'/>
          </div>
          <div>
          <h3 className="text-sm font-medium text-slate-700">Company Email:</h3>
          <input className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500" onChange={(e)=>setCompanyEmail(e.target.value)} value={companyEmail} required  type='email'/>
          </div>
          <div>
          <h3 className="text-sm font-medium text-slate-700">Country:</h3>
          <input className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500" onChange={(e)=>setCountry(e.target.value)} value={country} required type='text'/>
          </div>
          <button type='submit'className="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer">Create</button>
          
        </form>
        {notify["createWorkspace"].error&&<h3  className='text-red-500 text-center'>{notify["createWorkspace"].error}</h3>}
        {notify["createWorkspace"].success&&<h3  className='text-green-500 text-center'>{notify["createWorkspace"].success}</h3>}
      </div>
      <div className='bg-white rounded-xl border border-slate-200 shadow-sm p-6'>
        <h1 className='text-xl font-semibold text-slate-800 mb-5'>Manage Workspaces</h1>
        <div className='grid grid-cols-1 xl:grid-cols-2 gap-4'>
        {workspaces.length!=0?workspaces.map((workspace:WorkspaceType)=>{
          return (
            <div key={workspace.id} className='rounded-lg border border-slate-200 p-4 space-y-4 min-w-0'>
            
          <Workspace  profile={profile} workspace={workspace.id}/>
          {showEdit != workspace.id&&<button onClick={()=>setShowEdit(workspace.id)} className="bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer">Edit</button>}
          <button className='bg-red-50 text-red-600 px-4 py-2 rounded-lg text-sm hover:bg-red-100 cursor-pointer' onClick={()=>removeworkspace(workspace.id)} >Remove</button>


          {showEdit == workspace.id && 
          (
            <form className='mt-4 space-y-3' onSubmit={(e)=>handleeditsubmit(e,workspace.id)}>
            <h3 className="text-sm font-medium text-slate-700">Name:</h3>
            <input className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500" onChange={(e)=>setEditName(e.target.value)} value={editName} type='text'/>
            <h3 className="text-sm font-medium text-slate-700">Company Name:</h3>
            <input className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500" onChange={(e)=>setEditCompanyName(e.target.value)} value={editCompanyName} type='text'/>
            <h3 className="text-sm font-medium text-slate-700">Company Email:</h3>
            <input className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500" onChange={(e)=>setEditCompanyEmail(e.target.value)} value={editCompanyEmail} type='email'/>
            <h3 className="text-sm font-medium text-slate-700">Country:</h3>
            <input className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500" onChange={(e)=>setEditCountry(e.target.value)} value={editCountry} type='text'/>
            <button type='submit'className="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer">Edit</button>
            
            <button onClick={()=>setShowEdit("")} type='button' className="bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer">Cancel</button>
            {notify["editWorkspace"].error!=""&&<h3  className='text-red-500 text-center' >{notify["editWorkspace"].error}</h3>}
            {notify["editWorkspace"].success!=""&&<h3  className='text-green-500 text-center' >{notify["editWorkspace"].success}</h3>}

          </form>
          )}
          </div>
          )
          }) 
    
        : <h2 className="text-center text-sm text-slate-500 py-6">No workspace found.</h2>}
        </div>
      </div>
      <div className='bg-white rounded-xl border border-slate-200 shadow-sm p-6'>
        <h1 className='text-xl font-semibold text-slate-800 mb-5'>Manage Users</h1>
      <div className='grid grid-cols-1 xl:grid-cols-2 gap-4'>
          {users.length != 0?
          users.map((user:ProfileType)=> <User profile={profile} setUsers={setUsers}   user={user}/>):<h2 className="text-center text-sm text-slate-500 py-6">No user found.</h2> 
        }

      </div>
     </div>
     {notify["defaultError"].error && <h3  className='text-red-500 text-center'>{notify["defaultError"].error}</h3>}
    </section>
    
    </>
  )
}

export default AdminPanel
