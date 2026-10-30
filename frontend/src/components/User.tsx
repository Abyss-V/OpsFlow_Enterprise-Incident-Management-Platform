import type { Dispatch, SetStateAction } from "react"
import { useEffect, useState } from "react"
import { useAuth } from "./useAuth"
import { useNavigate } from "react-router-dom"
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
import type { WorkspaceType } from "./WorkspaceType"
import type { TeamType } from "./TeamType"
const User = ({user,setUsers,profile}:{user:ProfileType,setUsers:Dispatch<SetStateAction<Array<ProfileType>>>,profile:ProfileType}) => {
    const [notify,setNotify]= useState({"addUser":{"error":"","success":""},"teamUserEdit":{"error":"","success":""},"roleEdit":{"error":"","success":""},"teamUserRemove":{"error":"","success":""},defaultError: { error: "", success: "" },
handleUserRemove: { error: "", success: "" }})
    const [showEdit,setShowEdit] = useState("")
    const [role,setRole] = useState("")
    const [roles,setRoles] = useState([])
    const {token,logout} = useAuth()
    const [teams,setTeams] = useState<Array<TeamType>>([])
    const [workspace,setWorkspace] = useState("")
    const [workspaces,setWorkspaces] = useState<Array<WorkspaceType>>([])
    const [team,setTeam] = useState("")
    const navigate = useNavigate()

    const handleTeamAddUser = async()=>
        {

            if(team == "")
                {
                    setNotify(prev=> ({...prev,addUser:{"error":"Something wrong with the add","success":""}}))

                    return;
                }
            const addto = teams.find((t:TeamType)=>t.name == team &&t)?.id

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
                    setUsers((prev:Array<ProfileType>)=>prev.map((usr:ProfileType)=>usr.id==user.id ? addeduser:usr))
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
            catch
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
                        setUsers((prev:Array<ProfileType>)=>prev.map((usr:ProfileType)=>usr.id==user.id ? removedTeamUser:usr))
                        setNotify(prev=> ({...prev,teamUserRemove:{"error":"","success":"user has been removed from the team"}}))
                    
                
                    }
                else
                    {
                                        const message = await readApiError(res)
                        setNotify(prev=> ({...prev,teamUserRemove:{"error":message,"success":""}}))

                    }
                }
                catch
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
                    
                    setUsers((prev:Array<ProfileType>)=>prev.filter((usr:ProfileType)=>usr.id!=user.id && usr))
                    

                
            
                }
                else{
                                                        const message = await readApiError(res)
                                           setNotify(prev=> ({...prev,defaultError:{"error":message,"success":""}}))
                }
            }
            catch
            {
                                                           setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))

            }
            
        }
    
    const handleWorkspaceUserEdit = async()=>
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
                    setUsers((prev:Array<ProfileType>)=>prev.map((usr)=>usr.id==user.id ? editeduser:usr))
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
            catch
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
                    setUsers((prev:Array<ProfileType>)=>prev.map((u:ProfileType)=>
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
            catch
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
                 
                        setUsers((prev:Array<ProfileType>)=> prev.filter((usr:ProfileType)=>usr.id != user.id))

                  
                    }
                    else{
                                                 const message = await readApiError(res)
                                                                                           setNotify(prev=> ({...prev,handleUserRemove:{"error":message,"success":""}}))

                    }
                }
                catch
                {
                                           setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))
                }                
            }

        useEffect(()=>
            {
    
                if(profile.role == "WORKSPACEADMIN")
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
                    catch
                    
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
                }catch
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
                  catch
                  {
                                                               setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))

                  }
                }
                getWorkspaces()
       
            getRoles()
          
            // Intentionally run on mount using initial values.
            // eslint-disable-next-line react-hooks/exhaustive-deps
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
    <div className="rounded-lg border border-slate-200 p-4 space-y-4 min-w-0">
    <div className="space-y-2 text-sm text-slate-700 break-words [&_span]:font-semibold [&_span]:text-slate-500">
    <h2><span>Name:</span> {user.name}</h2>
    <h2><span>Email:</span> {user.email}</h2>
    <h2><span>Role:</span> {user.role}</h2>
    <h2><span>Workspace:</span> {user.workspace==null? "No workspace" : user.workspace}</h2>
    <h2><span>Team:</span> {user.team==null?"No team":user.team}</h2>
    <h2><span>Verified:</span> {user.workspace==null?"unjoined":user.verified?"Verified":"Unverified"}</h2>
    <h2><span>CreatedAt:</span> {user.createdAt}</h2>
    {notify["defaultError"].error && <h3 className="text-center text-red-500">{notify["defaultError"].error}</h3>}
  </div>
  {(showEdit=="" && profile.role == "PLATFORMADMIN") &&<button onClick={()=>{setShowEdit(user.id)}}className="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer">Edit</button>}
  {
    showEdit ==  user.id && (profile.role == "PLATFORMADMIN" || profile.role =="WORKSPACEADMIN" )?
    (
        <div className="mt-4 space-y-3 rounded-lg bg-slate-50 p-4">
          
            
            <h2>Role:</h2>
            <select className="w-full rounded-lg border  border-slate-300 bg-white px-3 py-2 text-sm text-slate-700" value={role} onChange={(e) => setRole(e.target.value)}>
            
            <option value="">Select a role...</option>
            {profile.role =="PLATFORMADMIN" && roles && roles.map((roleName:string)=>(!["EMPLOYEE","AGENT","PLATFORMADMIN","VISITOR"].includes(roleName))&&<option value={roleName}>{roleName}</option>)}
            {profile.role =="WORKSPACEADMIN" && roles && roles.map((roleName:string)=>(!["WORKSPACEADMIN","PLATFORMADMIN","VISITOR"].includes(roleName))&&<option value={roleName}>{roleName}</option>)}
            
</select>
{user.workspace == null && (<select className="w-full rounded-lg border  border-slate-300 bg-white px-3 py-2 text-sm text-slate-700" value={workspace} onChange={(e)=>setWorkspace(e.target.value)}>
                <option>Select Workspace...</option>
                {workspaces && workspaces.map((w:WorkspaceType)=><option value={w.id}>{w.id}</option>)}

            </select>)}
<button onClick={()=>handleUserEdit()}className="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer">Edit Role</button>



            
            
        </div>
    ):""
  }
  {notify["roleEdit"].error!=""&&<h3 className='text-red-500 text-center'>{notify["roleEdit"].error}</h3>}
  {notify["roleEdit"].success&&<h3 className='text-green-500 text-center'>{notify["roleEdit"].success}</h3>}
  { profile.role=="PLATFORMADMIN" &&
  (
    <>

  <button  onClick={()=>handleUserRemove()} className="bg-red-50 text-red-600 px-4 py-2 rounded-lg text-sm hover:bg-red-100 cursor-pointer">Remove</button>
{notify["handleUserRemove"].error && <h3 className="text-center text-red-500">{notify["handleUserRemove"].error}</h3>}  
  </>
  )}
   {(showEdit=="" && user.team && profile.role == "WORKSPACEADMIN") &&<button onClick={()=>{setShowEdit(user.id)}}className="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer">Edit</button>}
   {(showEdit=="" && !user.team && profile.role == "WORKSPACEADMIN") &&<button onClick={()=>{setShowEdit(user.id)}}className="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer">Add</button>}
   {showEdit == user.id  && profile.role == "WORKSPACEADMIN"  && (
            <div className="mt-4 space-y-3 rounded-lg bg-slate-50 p-4">
            <h2>Team:</h2>
            <select className="w-full rounded-lg border  border-slate-300 bg-white px-3 py-2 text-sm text-slate-700" value={team} onChange={(e) => setTeam(e.target.value)}>
                  
                  <option value="">Select a team...</option>
                  {teams && teams.map((t:TeamType)=><option value={t.name}>{t.name}</option>)}
                  </select>
                  {notify.teamUserEdit.error && (
  <h3 className="text-red-500 text-center">
    {notify.teamUserEdit.error}
  </h3>
)}
{notify.teamUserEdit.success && (
  <h3 className="text-green-500 text-center">
    {notify.teamUserEdit.success}
  </h3>
)}
                  {notify["addUser"].error!=""&&<h3 className='text-red-500 text-center'>{notify["addUser"].error}</h3>}
                  {notify["addUser"].success&&<h3 className='text-green-500 text-center'>{notify["addUser"].success}</h3>}
        <button className="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer" onClick={user.team ?()=>handleWorkspaceUserEdit():()=>handleTeamAddUser()}>{user.team?"Edit Team":"Add"}</button>
        
    
</div>)}
{profile.role == "WORKSPACEADMIN" &&(<>
   
    {user.team && (
        <>
          {notify["teamUserRemove"].error!=""&&<h3 className='text-red-500 text-center'>{notify["teamUserRemove"].error}</h3>}
          {notify["teamUserRemove"].success&&<h3 className='text-green-500 text-center'>{notify["teamUserRemove"].success}</h3>}
        <button  onClick={()=>handleTeamUserRemove()} className="bg-red-50 text-red-600 px-4 py-2 rounded-lg text-sm hover:bg-red-100 cursor-pointer">Kick</button></>)}
    <button  onClick={()=>handleWorkspaceUserRemove()}className="bg-red-50 text-red-600 px-4 py-2 rounded-lg text-sm hover:bg-red-100 cursor-pointer">Remove</button></>)}
  </div>
  )
}

export default User