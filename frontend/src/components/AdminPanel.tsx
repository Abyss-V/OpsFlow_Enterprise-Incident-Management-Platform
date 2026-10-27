import { useEffect, useState } from 'react'
import Navbar from './Navbar'
import Footer from './Footer'
import { useAuth } from './AuthContext'
import Workspace from './Workspace'
import { useNavigate } from 'react-router-dom'
import User from './User'
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'

type WorkspaceType = 
{
  companyEmail: string;
  companyName: string;
  country: string;
  id: string;
  name:string
}
const AdminPanel = ({profile}:{profile:ProfileType}) => {
  const [notify,setNotify]= useState({"createWorkspace":{"error":"","success":""},"editWorkspace":{"error":"","success":""},"removeWorkspace":{"error":"","success":""},"defaultError":{"error":"","success":""}})

  const {token,isAuthenticated,logout} = useAuth();
  const [name,setName] = useState("")
  const [companyName,setCompanyName] = useState("")
  const [companyEmail,setCompanyEmail] = useState("")
  const [country,setCountry] = useState("")
  const [workspaces,setWorkspaces] = useState<Array<WorkspaceType>>([])
  const [editName,setEditName] = useState("")
  const [users,setUsers] = useState([])
  const [editCompanyName,setEditCompanyName] = useState("")
  const [editCompanyEmail,setEditCompanyEmail] = useState("")
  const [editCountry,setEditCountry] = useState("")
  const [showEdit,setShowEdit] = useState("")
  const navigate = useNavigate()
  const handlecreatesubmit = async(e:any)=>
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
        const data = await fetch("http://localhost:8080/api/workspaces",requestOptions)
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
    }catch(err:any)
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
    const handleeditsubmit = async(e:any,id)=>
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
          const data = await fetch(`http://localhost:8080/api/workspaces/${id}`,requestOptions)
          if(data.status==401)
            {
              logout()
              navigate("/")
              return;
            }
          if(data.ok)
          {
            const ws = await data.json()
            setWorkspaces((prev)=> prev.map((workspace)=> workspace.id == id ? ws :workspace))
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
      }catch(err:any)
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
    const removeworkspace = async(id)=>
      {

       
            const requestOptions = 
        {
            method:'DELETE',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
        }
        try{
            const res = await fetch(`http://localhost:8080/api/workspaces/${id}`,requestOptions)
            if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
            if(res.ok)
              {
                setWorkspaces((prev)=> prev.filter((workspace)=>workspace.id != id))
              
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
              const res = await fetch("http://localhost:8080/api/users",requestOptions)
            if(res.status==401)
              {
                logout()
                navigate("/")
                return;
              }
            if(res.ok)
              {
                const us = await res.json()
                setUsers(us.filter((user)=>user.role != "PLATFORMADMIN"))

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
            const res = await fetch("http://localhost:8080/api/workspaces",requestOptions)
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
        },[])
        useEffect(()=>
          {
            if(isAuthenticated == false)
              {
                logout()
                navigate("/")
                return;
              }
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
    <section className='admin-panel-container'>
      <h1 className='admin-panel-title'>Admin Panel</h1>
      <div className='create-workspace-container'>
        <h1>Create Workspace</h1>
        <form className='create-workspace-form' onSubmit={(e)=>handlecreatesubmit(e)}>
          <div >
          <h3>Name:</h3>
          <input onChange={(e)=>setName(e.target.value)} value={name} required type='text'/>
          </div>
          <div>
          <h3>Company Name:</h3>
          <input onChange={(e)=>setCompanyName(e.target.value)} value={companyName}  required  type='text'/>
          </div>
          <div>
          <h3>Company Email:</h3>
          <input onChange={(e)=>setCompanyEmail(e.target.value)} value={companyEmail} required  type='email'/>
          </div>
          <div>
          <h3>Country:</h3>
          <input onChange={(e)=>setCountry(e.target.value)} value={country} required type='text'/>
          </div>
          <button type='submit'>Create</button>
          
        </form>
        {notify["createWorkspace"].error&&<h3 className='error'>{notify["createWorkspace"].error}</h3>}
        {notify["createWorkspace"].success&&<h3 className='success'>{notify["createWorkspace"].success}</h3>}
      </div>
      <div className='edit-workspace-container'>
        <h1 className='edit-workspace-title'>Manage Workpace</h1>
        <div className='manage-workspace'>
        {workspaces.length!=0?workspaces.map((workspace)=>{
          return (
            <div className='workspaces-container'>
            
          <Workspace key={workspace.id} profile={profile} workspace={workspace.id}/>
          {showEdit != workspace.id&&<button onClick={()=>setShowEdit(workspace.id)}>Edit</button>}
          <button className='red-btn' onClick={()=>removeworkspace(workspace.id)}>Remove</button>
               {notify["defaultError"].error && <h3>{notify["defaultError"].error}</h3>}


          {showEdit == workspace.id && 
          (
            <form className='edit-workspace-form' onSubmit={(e)=>handleeditsubmit(e,workspace.id)}>
            <h3>Name:</h3>
            <input onChange={(e)=>setEditName(e.target.value)} value={editName} type='text'/>
            <h3>Company Name:</h3>
            <input onChange={(e)=>setEditCompanyName(e.target.value)} value={editCompanyName} type='text'/>
            <h3>Company Email:</h3>
            <input onChange={(e)=>setEditCompanyEmail(e.target.value)} value={editCompanyEmail} type='email'/>
            <h3>Country:</h3>
            <input onChange={(e)=>setEditCountry(e.target.value)} value={editCountry} type='text'/>
            <button type='submit'>Edit</button>
            
            <button onClick={()=>setShowEdit("")} type='button' className='red-btn'>Cancel</button>
            {notify["editWorkspace"].error!=""&&<h3 className='error' style={{color:"rgb(193, 60, 60)"
            }}>{notify["editWorkspace"].error}</h3>}
            {notify["editWorkspace"].success!=""&&<h3 className='success' style={{color:"rgb(82, 172, 82)"
            }}>{notify["editWorkspace"].success}</h3>}

          </form>
          )}
          </div>
          )
          }) 
    
        : <h2 className='notfound'>No workspace found.</h2>}
        </div>
      </div>
      <div className='users-section'>
        <h1>Manage Users</h1>
      <div className='users-container'>
          {users.length != 0?
          users.map((user)=> <User profile={profile} setUsers={setUsers}   user={user}/>):<h2 className='notfound'>No workspace found.</h2> 
        }

      </div>
     </div>
     {notify["defaultError"].error && <h3 className='error'>{notify["defaultError"].error}</h3>}
    </section>
    <Footer profile={profile}/>
    </>
  )
}

export default AdminPanel