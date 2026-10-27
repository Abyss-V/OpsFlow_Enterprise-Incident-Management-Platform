import { useEffect, useState } from "react"
import { useAuth } from "./AuthContext"
import { useNavigate } from "react-router-dom"
import Workspace from "./Workspace"
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
const User = ({user,setUsers,profile}:{user:ProfileType,setUsers:any,profile:ProfileType}) => {
    const [notify,setNotify]= useState({"addUser":{"error":"","success":""},"teamUserEdit":{"error":"","success":""},"roleEdit":{"error":"","success":""},"teamUserRemove":{"error":"","success":""},defaultError: { error: "", success: "" },
handleUserRemove: { error: "", success: "" }})
    const [showEdit,setShowEdit] = useState("")
    const [role,setRole] = useState("")
    const [roles,setRoles] = useState([])
    const {token,logout} = useAuth()
    const [teams,setTeams] = useState([])
    const [workspace,setWorkspace] = useState("")
    const [services,setServices] = useState([])
    const [workspaces,setWorkspaces] = useState([])
    const [team,setTeam] = useState("")
    const navigate = useNavigate()

    const handleTeamAddUser = async(e)=>
        {
            if(team == "")
                {
                    setNotify(prev=> ({...prev,addUser:{"error":"Something wrong with the add","success":""}}))

                    return;
                }
            const addto = teams.find((t)=>t.name == team &&t)?.id

            const requestOptions = 
            {
                method:'POST',
                headers:{'Content-Type':'application/text',Authorization:`Bearer ${token}`},
                body:user.email
            }
            try
            {
            const res =  await fetch(`http://localhost:8080/api/workspaces/${user.workspace}/teams/${addto}/users`,requestOptions)
            if(res.status==401)
                {
                    logout()
                    navigate("/")
                    return;
                }
            if(res.ok)
                {
                    const addeduser = await res.json()
                    setUsers((prev)=>prev.map((usr)=>usr.id==user.id ? addeduser:usr))
                    setNotify(prev=> ({...prev,addUser:{"error":"","success":"user added to the team"}}))
          
                    setShowEdit("")
                    setTeam("")
            
                }
                else
                    {
                                                                const message = await readApiError(res)
                    setNotify(prev=> ({...prev,addUser:{"error":message,"success":""}}))

                    }
            }
            catch(err)
            {
                                    setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with server","success":""}}))

            }
        }
        const handleTeamUserRemove = async()=>
            {
                const requestOptions = 
                {
                    method:'DELETE',
                    headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`}
                }
                try
                {
                const res =  await fetch(`http://localhost:8080/api/workspaces/${user.workspace}/teams/${user.team}/users/${user.id}`,requestOptions)
                if(res.status==401)
                    {
                        logout()
                        navigate("/")
                        return;
                    }
                if(res.ok)
                    {
                        const removedTeamUser = await res.json()
                        setUsers((prev)=>prev.map((usr)=>usr.id==user.id ? removedTeamUser:usr))
                        setNotify(prev=> ({...prev,teamUserRemove:{"error":"","success":"user has been removed from the team"}}))
                    
                
                    }
                else
                    {
                                        const message = await readApiError(res)
                        setNotify(prev=> ({...prev,teamUserRemove:{"error":message,"success":""}}))

                    }
                }
                catch(err)
                {
                                           setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))

                }
            }
    const handleWorkspaceUserRemove = async()=>
        {
            const requestOptions = 
            {
                method:'DELETE',
                headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`}
            }
            try
            {
            const res =  await fetch(`http://localhost:8080/api/workspaces/${user.workspace}/users/${user.id}`,requestOptions)
            if(res.status==401)
                {
                    logout()
                    navigate("/")
                    return;
                }
            if(res.ok)
                {
                    
                    setUsers((prev)=>prev.filter((usr)=>usr.id!=user.id && usr))
                    

                
            
                }
                else{
                                                        const message = await readApiError(res)
                                           setNotify(prev=> ({...prev,defaultError:{"error":message,"success":""}}))
                }
            }
            catch(err)
            {
                                                           setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))

            }
            
        }
    
    const handleWorkspaceUserEdit = async(e)=>
        {
            const requestOptions = 
            {
                method:'PUT',
                headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
                body:JSON.stringify({newTeamName:team})
            }
            try{
            const res =  await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/users/${user.id}`,requestOptions)
            if(res.status==401)
                {
                    logout()
                    navigate("/")
                    return;
                }
            if(res.ok)
                {
                    const editeduser =  await res.json()
                    setUsers((prev)=>prev.map((usr)=>usr.id==user.id ? editeduser:usr))
                    setShowEdit("")
                    setTeam("")
                    setNotify(prev=> ({...prev,teamUserEdit:{"error":"","success":"User team is edited"}}))

                
            
                }
                else
                    {
                                                                                const message = await readApiError(res)
                setNotify(prev=> ({...prev,teamUserEdit:{"error":message,"success":""}}))

                    }
                }
            catch(err)
            {
                           setNotify(prev=> ({...prev,defaultError:{"error":"Something wrong with the server","success":""}}))

            }
        }
    const handleUserEdit = async()=>
        {
            if(user.workspace == null && workspace === "")
                {
                    setNotify(prev=> ({...prev,roleEdit:{"error":"you must select a workspace","success":""}}))
                    return
                }
            const requestOptions = 
            {
                method:'PUT',
                headers:{'Content-Type':'application/text',Authorization:`Bearer ${token}`},
                body:role
            };
            try{
            const res =  await fetch(`http://localhost:8080/api/workspaces/${user.workspace? user.workspace: workspace}/users/${user.id}/role`,requestOptions)
            if(res.status==401)
                {
                    logout()
                    navigate("/")
                    return;
                }
            if(res.ok)
                {
                    const usr = await res.json()
                    setNotify(prev=> ({...prev,roleEdit:{"error":"","success":"Role changed"}}))

                    setShowEdit("")
                    setUsers((prev)=>prev.map((u)=>
                        {
                            if(u.id == user.id)
                                {
                                    return(usr)
                                }
                            else
                            {
                                return(u)
                            }
                        }))
                }
                else
                    {
                         const message = await readApiError(res)
                                             setNotify(prev=> ({...prev,roleEdit:{"error":message,"success":""}}))

                    }
                }
            catch(err)
            {
                setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))
    
            }
            
        }
        const handleUserRemove = async()=>
            {
                const requestOptions = 
                {
                    method:'DELETE',
                    headers:{Authorization:`Bearer ${token}`}
                }
                try{
                const res =  await fetch(`http://localhost:8080/api/users/${user.id}`,requestOptions)
                if(res.status==401)
                    {
                        logout()
                        navigate("/")
                        return;
                    }
                if(res.ok)
                    {
                 
                        setUsers((prev)=> prev.filter((usr)=>usr.id != user.id))

                  
                    }
                    else{
                                                 const message = await readApiError(res)
                                                                                           setNotify(prev=> ({...prev,handleUserRemove:{"error":message,"success":""}}))

                    }
                }
                catch(err)
                {
                                           setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))
                }                
            }

        useEffect(()=>
            {
    
                if(user.role == "WORKSPACEADMIN")
                {
                const getTeams = async()=>
                    {
                      const requestOptions = 
                      {
                          method:'GET',
                          headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
                      }
                      try{
                      const res = await fetch(`http://localhost:8080/api/workspaces/${user.workspace}/teams`,requestOptions)
                    if(res.status==401)
                      {
                        logout()
                        navigate("/")
                        return;
                      }
                    if(res.ok)
                      {
                        const team = await res.json()
                        setTeams(team)
            
                      }
                      else
                        {
                                                                             const message = await readApiError(res)
                                           setNotify(prev=> ({...prev,defaultError:{"error":message,"success":""}}))

                        }
                    }
                    catch(err)
                    
                    {
                                           setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))
                    }
                    }
                    const getServices = async()=>
                      {
                        const requestOptions = 
                        {
                            method:'GET',
                            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
                        }
                        try{
                        const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/services`,requestOptions)
                      if(res.status==401)
                        {
                          logout()
                          navigate("/")
                          return;
                        }
                      if(res.ok)
                        {
                          const service = await res.json()
                          setServices(service)
                          
              
                        }
                        else
                            {
                                   const message = await readApiError(res)
                                           setNotify(prev=> ({...prev,defaultError:{"error":message,"success":""}}))
                            }
                      }
                      catch(err)
                      
                      {
                                                                  setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))

                      }
                      }
                      getTeams()
                    }
                const getRoles = async()=>
                    {

                    
            const requestOptions = 
            {
                method:'GET',
                headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
              
            }
            try{
            const res =  await fetch(`http://localhost:8080/api/users/roles`,requestOptions)
            if(res.status==401)
                {
                    logout()
                    navigate("/")
                    return;
                }
            if(res.ok)
                {
                const rolesJson = await res.json()
                setRoles(rolesJson) 
        
                }
                else
                    {
                           const message = await readApiError(res)
                                           setNotify(prev=> ({...prev,defaultError:{"error":message,"success":""}}))
                    }
                }catch(err)
                {
                       
                                           setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))
                }
            }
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
                        }
             
                  }
                  catch(err)
                  {
                                                               setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))

                  }
                }
                getWorkspaces()
       
            getRoles()
          
            },[])
        useEffect(()=>
            {
                const timer = setTimeout(() => {
                    setNotify({"addUser":{"error":"","success":""},"teamUserEdit":{"error":"","success":""},"roleEdit":{"error":"","success":""},"teamUserRemove":{"error":"","success":""},defaultError: { error: "", success: "" },
handleUserRemove: { error: "", success: "" }})
                }, 2000);
                
                return () => clearTimeout(timer);
            
            },[notify])
        
  return (
    <div className="user-container">
    <div className="user-info-container">
    <h2><span>Name:</span> {user.name}</h2>
    <h2><span>Email:</span> {user.email}</h2>
    <h2><span>Role:</span> {user.role}</h2>
    <h2><span>Workspace:</span> {user.workspace==null? "No workspace" : user.workspace}</h2>
    <h2><span>Team:</span> {user.team==null?"No team":user.team}</h2>
    <h2><span>Verified:</span> {user.workspace==null?"unjoined":user.verified?"Verified":"Unverified"}</h2>
    <h2><span>CreatedAt:</span> {user.createdAt}</h2>
    {notify["defaultError"].error && <h3 className="error">{notify["defaultError"].error}</h3>}
  </div>
  {(showEdit=="" && profile.role == "PLATFORMADMIN") &&<button onClick={()=>{setShowEdit(user.id)}}>Edit</button>}
  {
    showEdit ==  user.id && (profile.role == "PLATFORMADMIN" || profile.role =="WORKSPACEADMIN" )?
    (
        <div className="edit-user-container">
          
            
            <h2>Role:</h2>
            <select value={role} onChange={(e) => setRole(e.target.value)}>
            
            <option value="">Select a role...</option>
            {profile.role =="PLATFORMADMIN" && roles && roles.map((roleName)=>(!["EMPLOYEE","AGENT","PLATFORMADMIN","VISITOR"].includes(roleName))&&<option value={roleName}>{roleName}</option>)}
            {profile.role =="WORKSPACEADMIN" && roles && roles.map((roleName)=>(!["WORKSPACEADMIN","PLATFORMADMIN","VISITOR"].includes(roleName))&&<option value={roleName}>{roleName}</option>)}
            
</select>
{user.workspace == null && (<select value={workspace} onChange={(e)=>setWorkspace(e.target.value)}>
                <option>Select Workspace...</option>
                {workspaces && workspaces.map((w)=><option value={w.id}>{w.id}</option>)}

            </select>)}
<button onClick={()=>handleUserEdit()}>Edit Role</button>



            
            
        </div>
    ):""
  }
  {notify["roleEdit"].error!=""&&<h3 className='error'>{notify["roleEdit"].error}</h3>}
  {notify["roleEdit"].success&&<h3 className='success'>{notify["roleEdit"].success}</h3>}
  { profile.role=="PLATFORMADMIN" &&
  (
    <>

  <button  className="remove-user"onClick={()=>handleUserRemove()}>Remove</button>
{notify["handleUserRemove"].error && <h3 className="error">{notify["handleUserRemove"].error}</h3>}  
  </>
  )}
   {(showEdit=="" && user.team && profile.role == "WORKSPACEADMIN") &&<button onClick={()=>{setShowEdit(user.id)}}>Edit</button>}
   {(showEdit=="" && !user.team && profile.role == "WORKSPACEADMIN") &&<button onClick={()=>{setShowEdit(user.id)}}>Add</button>}
   {showEdit == user.id  && profile.role == "WORKSPACEADMIN"  && (
            <div className="edit-user-container">
            <h2>Team:</h2>
            <select value={team} onChange={(e) => setTeam(e.target.value)}>
                  
                  <option value="">Select a team...</option>
                  {teams && teams.map((t)=><option value={t.name}>{t.name}</option>)}
                  </select>
                  {notify["addUser"].error!=""&&<h3 className='error'>{notify["addUser"].error}</h3>}
                  {notify["addUser"].success&&<h3 className='success'>{notify["addUser"].success}</h3>}
        <button onClick={user.team ?(e)=>handleWorkspaceUserEdit(e):(e)=>handleTeamAddUser(e)}>{user.team?"Edit Team":"Add"}</button>
        
    
</div>)}
{profile.role == "WORKSPACEADMIN" &&(<>
   
    {user.team && (
        <>
          {notify["teamUserRemove"].error!=""&&<h3 className='error'>{notify["teamUserRemove"].error}</h3>}
          {notify["teamUserRemove"].success&&<h3 className='success'>{notify["teamUserRemove"].success}</h3>}
        <button  className="remove-user"onClick={()=>handleTeamUserRemove()}>Kick</button></>)}
    <button  className="remove-user"onClick={()=>handleWorkspaceUserRemove()}>Remove</button></>)}
  </div>
  )
}

export default User