import { useEffect, useState } from 'react'
import Navbar from './Navbar'
import { useNavigate } from 'react-router-dom'
import { useAuth } from './useAuth'
import User from './User'
import Team from './Team'
import Service from './Service'
import Incident from './Incident'
import { readApiError } from './utils/apiError'


import type { ProfileType } from './ProfileType'
import type { ServiceType } from './ServiceType'
import type { TeamType } from './TeamType'
import type { IncidentType } from './IncidentType'
import { type IncidentsType } from './IncidentsType'
const WorkspaceAdminPanel = ({profile}:{profile:ProfileType}) => {
  const [users,setUsers]= useState<Array<ProfileType>>([])
  const [teams,setTeams] = useState<Array<TeamType>>([])
  const [services,setServices] = useState<Array<ServiceType>>([])
  const [showServiceForm,setShowServiceForm] = useState(false)
  const navigate = useNavigate()
  const {token,logout} = useAuth()
  const [showTeamForm,setShowTeamForm] = useState(false)
  const [incidents,setIncidents] = useState<IncidentsType>({items:[],nextCursor:''})
  const [editTeamName,setEditTeamName] = useState("")
  const [teamName,setTeamName] = useState("")
  const [showEditTeamForm,setShowEditTeamForm] = useState("")
  const [team,setTeam] = useState("")
  const [editTeam,setEditTeam] = useState("")
  const [serviceName,setServiceName] = useState("")
  const [editServiceName,setEditServiceName] = useState("")
  const [loading,setLoading] = useState(true)
  const [notify,setNotify]= useState({"createTeam":{"error":"","success":""},"editTeam":{"error":"","success":""},"createService":{"error":"","success":""},"editService":{"error":"","success":""},"removeService":{"error":"","success":""},"removeTeam":{"error":"","success":""},"editIncident":{"error":"","success":""},"handleJoin":{"error":"","success":""},"defaultError":{"error":"","success":""}})
  const [showEditServiceForm,setShowEditServiceForm] = useState("")
  const [email,setEmail] = useState("")
  const fetchIncidents=async(cursor:string | null)=>
    { 
      const requestOptions = 
      {
        method:'GET',
        headers:
        {
          'Content-Type':'application/json',
          Authorization:`Bearer ${token}`
        }
      }
    
        const params = new URLSearchParams({size:"10"
        })
        if(cursor) params.set("cursor",cursor)
        const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/incidents?${params}`,requestOptions)
        if(res.status == 401)
          {
            logout()
            navigate("/")
            throw new Error("Your session has expired");

          }
        if(res.ok)
          {
              const data  = await res.json()
              return data
                
       
          }
          if (!res.ok) {
    throw new Error(await readApiError(res));
  }
        
    }
    const getIncidents = (cursor:string | null)=>
      {
        fetchIncidents(cursor).then((data)=> setIncidents(prev=>({items:cursor?
                [...prev.items,...data.items]
                : data.items,
                nextCursor:data.nextCursor}))).catch((err:unknown)=>
                  {
                
      setNotify(prev => ({
        ...prev,
        defaultError: {
          error: err instanceof Error
            ? err.message
            : "Something wrong with server",
          success: "",
        },
      }));
    }).finally(()=>setLoading(false))
                  
      }
  const handlejoin = async(e:React.FormEvent<HTMLFormElement>)=>
    {
      e.preventDefault()
      try{
        const requestOptions = 
        {
          method:'PUT',
          headers:
          {
            "Content-Type":"application/text",
            Authorization:`Bearer ${token}`
          },
          body:email
        }

        const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/join`,requestOptions)
        if(res.status == 401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
        {
          const data = await res.json()
          setUsers(prev=>[...prev,data])
          setNotify(prev=> ({...prev,handleJoin:{"error":"","success":"user added to workspace"}}))

          return;
        }

        else
        {

                  const message = await readApiError(res)
                            setNotify(prev=> ({...prev,handleJoin:{"error":message,"success":""}}))


        }
      }
      catch
      {
        setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))

      }
    }
  const handleRemoveService = async(id:string)=>{

    const requestOptions = 
      {
          method:'DELETE',
          headers:{Authorization:`Bearer ${token}`},
      
      }
      try{
        const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/services/${id}`,requestOptions)
        if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {

            setServices((prev:Array<ServiceType>)=>prev.filter((s:ServiceType)=>s.id != id && s ))
            setShowEditServiceForm("")
       
          }
          else
          {
                           const message = await readApiError(res)

            setNotify(prev=> ({...prev,removeService:{"error":message,"success":""}}))
            return;
          }
        }
        catch
        
        {
                     setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))

        }
  }
  const handleEditService = async(e:React.FormEvent<HTMLFormElement>,id:string)=>
    {
      e.preventDefault()
      const editedTeam = teams.find((t:TeamType)=>t.name==editTeam&&t)?.id
      
      const requestOptions = 
      {
          method:'PUT',
          headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
          body: JSON.stringify({name:editServiceName,team:editedTeam})
      }
      try{
        const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/services/${id}`,requestOptions)
        if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {
            const service = await res.json()
            setServices((prev:Array<ServiceType>)=>prev.map((s:ServiceType)=>s.id == service.id? service : s ))
            setNotify(prev=> ({...prev,editService:{"error":"","success":"service has been Edited"}}))
            setShowEditServiceForm("")
            setEditServiceName("")
            setEditTeam("")
          }
        
          else
        {     
                                     const message = await readApiError(res)
       setNotify(prev=> ({...prev,editService:{"error":message,"success":""}}))

  
        }
      }
        catch
        
        {
       setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))
        }
    }
  const handleCreateService = async(e:React.FormEvent<HTMLFormElement>)=>
    {
      e.preventDefault()
      const editedTeam = teams.find((t:TeamType)=>t.name==team&&t)?.id

      const requestOptions = 
      {
          method:'POST',
          headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
          body: JSON.stringify({name:serviceName,team:editedTeam})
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
            setServices((prev:Array<ServiceType>)=>[...prev,service])
            setNotify(prev=> ({...prev,createService:{"error":"","success":"service has been created"}}))

            setShowServiceForm(false)
            setServiceName("")
            setTeam("")
          }
          else
          {
                                                 const message = await readApiError(res)

                     setNotify(prev=> ({...prev,createService:{"error":message,"success":""}}))
          }
        }
        catch
        
        {
                     setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))
        }
    }
  const handleEditTeam = async(e:React.FormEvent<HTMLFormElement>,id:string)=>
    {
      e.preventDefault() 
      const requestOptions = 
      {
          method:'PUT',
          headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
          body: JSON.stringify({teamName:editTeamName})
      }
      try{
      const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/teams/${id}`,requestOptions)
      if(res.status==401)
        {
          logout()
          navigate("/")
          return;
        }
      if(res.ok)
        {
          const team = await res.json()
          setTeams((prev:Array<TeamType>)=>prev.map((t:TeamType)=>t.id == team.id? team:t))
        setNotify(prev=> ({...prev,editTeam:{"error":"","success":"Team has been edited"}}))
          setEditTeamName("")
          setShowEditTeamForm("")
        }
        else
        {
                                                           const message = await readApiError(res)

          setNotify(prev=> ({...prev,editTeam:{"error":message,"success":""}}))
        }
      }
      catch
      
      {
          setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))
      }
    }
  const handleCreateTeam = async(e:React.FormEvent<HTMLFormElement>)=>
    {
      e.preventDefault() 
      const requestOptions = 
          {
              method:'POST',
              headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
              body: JSON.stringify({name:teamName})
          }
          try{
          const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/teams`,requestOptions)
          if(res.status==401)
            {
              logout()
              navigate("/")
              return;
            }
          if(res.ok)
            {
              const team = await res.json()
              setTeams((prev:Array<TeamType>)=>[...prev,team])
              setNotify(prev=> ({...prev,createTeam:{"error":"","success":"Team has been created"}}))
              setTeamName("")
              setShowTeamForm(false)
  
            }
            else
            {
                                                                         const message = await readApiError(res)

              setNotify(prev=> ({...prev,createTeam:{"error":message,"success":""}}))
             
            }
          }
          catch
          
          {
                         setNotify(prev=> ({...prev,createTeam:{"error":"something wrong with the server","success":""}}))

          }
    }
    const handleRemoveTeam = async(id:string)=>
      {
   
        const requestOptions = 
            {
                method:'DELETE',
                headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`}
            }
            try{
            const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/teams/${id}`,requestOptions)
            if(res.status==401)
              {
                logout()
                navigate("/")
                return;
              }
            if(res.ok)
              {
                setTeams((prev:Array<TeamType>)=>prev.filter((t:TeamType)=>t.id != id && t))

    
              }
              else
              {
              
                                                                                         const message = await readApiError(res)

                  setNotify(prev=> ({...prev,removeTeam:{"error":message,"success":""}}))
                  
                
              }
            
            }
            catch
            
            {
                                setNotify(prev=> ({...prev,removeTeam:{"error":"something wrong with the server","success":""}}))

            }
      }
  useEffect(()=>
    {

  
      const getTeams = async()=>
        {
          const requestOptions = 
          {
              method:'GET',
              headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
          }
          try{
          const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/teams`,requestOptions)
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
          catch
          
          {
            setNotify(prev=> ({...prev,defaultError:{"error":"something wrong with the server","success":""}}))
          }
          }
      const getUsers = async()=>
        {
          const requestOptions = 
          {
              method:'GET',
              headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
          }
          try{
          const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/users`,requestOptions)
        if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {
            const us = await res.json()
            setUsers(us.filter((user:ProfileType)=>user.role != "WORKSPACEADMIN"))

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
        getUsers()
        getTeams()
        getServices()
        getIncidents("")
    // Intentionally run on mount using initial values.
    // eslint-disable-next-line react-hooks/exhaustive-deps
    },[])
    useEffect(()=>
      {
          const timer = setTimeout(() => {
            setNotify({"createTeam":{"error":"","success":""},"editTeam":{"error":"","success":""},"createService":{"error":"","success":""},"editService":{"error":"","success":""},"removeService":{"error":"","success":""},"removeTeam":{"error":"","success":""},"editIncident":{"error":"","success":""},"handleJoin":{"error":"","success":""},"defaultError":{"error":"","success":""}})

              }, 2000);
          
          return () => clearTimeout(timer);
      
      },[notify])
  
  return (
    <>
    <Navbar profile={profile}/>
    <section className='ml-64 min-h-screen bg-slate-50 p-8 space-y-6'>
            <h1 className='text-2xl font-bold text-slate-900'>Workspace Admin Panel</h1>
            <div className='bg-white rounded-xl border border-slate-200 shadow-sm p-6'>
              <h2 className="text-xl font-semibold text-slate-800 mb-5">Manage Workspace Users</h2>
              <div className='grid grid-cols-1 xl:grid-cols-2 gap-4'>
                {users.length != 0 ? users.map((user:ProfileType)=><User  profile={profile} user={user} setUsers={setUsers}/> ):<h2 className="text-center text-sm text-slate-500 py-6">no user found.</h2>}
              </div>
            </div>
            <div className='bg-white rounded-xl border border-slate-200 shadow-sm p-6'>
              <h2 className='text-xl font-semibold text-slate-800 mb-5'>Manage Workspace Teams</h2>
              <div className='grid grid-cols-1 xl:grid-cols-2 gap-4'>
             
                {teams.length != 0?
                  teams.map((team:TeamType)=> (
                    <div className='rounded-lg border border-slate-200 p-4 space-y-3'>
                  <Team team={team} error={notify['removeTeam'].error}/>
                  {!showEditTeamForm&& <button onClick={()=>setShowEditTeamForm(team.id)} className='bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer'>Edit</button>}

                  <button onClick={()=>handleRemoveTeam(team.id)} className='bg-red-50 text-red-600 px-4 py-2 rounded-lg text-sm hover:bg-red-100 cursor-pointer'>Remove</button>

                  {showEditTeamForm == team.id &&(

                    <form  className="mt-4 space-y-3" onSubmit={(e)=>handleEditTeam(e,team.id)}>
                      <h3>Team Name:</h3>
                      <input  className='w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-blue-500 outline-none' value={editTeamName} onChange={(e)=>setEditTeamName(e.target.value)}/>
                      <button className='bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer'>Edit</button>
                      <button onClick={()=>setShowEditTeamForm("")} type='button' className='	bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer'>Cancel</button>
                      {notify['editTeam'].error!=""&&<h3 className='text-red-500 text-center'>{notify['editTeam'].error}</h3>}
                      {notify['editTeam'].success&&<h3 className='text-green-500 text-center'>{notify['editTeam'].success}</h3>}
                    </form>
                  )}
                  </div>
                  )) : <h3 className="text-center text-sm text-slate-500 py-6">not team found.</h3>}
                  
              </div>
              <div className='mt-5'>
                {!showTeamForm&&<button onClick={()=>setShowTeamForm(!showTeamForm)} className='	bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer'>Create</button>}
                
                {showTeamForm&&
                (
                  <form className="mt-4 space-y-3" onSubmit={(e)=>handleCreateTeam(e)}>
                  <h3>Team name:</h3>
                  <input   className='w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-blue-500 outline-none' value={teamName} onChange={(e)=>setTeamName(e.target.value)}/>
                  <button className='	bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer'>Create</button>
                  {notify['createTeam'].error!=""&&<h3 className='text-red-500 text-center'>{notify['createTeam'].error}</h3>}
                </form>
                )}
                                  {notify['createTeam'].success&&<h3 className='text-green-500 text-center'>{notify['createTeam'].success}</h3>}

              </div>
              <div>
             
              </div>
            </div>
            <div className='bg-white rounded-xl border border-slate-200 shadow-sm p-6'>
              <h2 className='text-xl font-semibold text-slate-800 mb-5'>Manage Workspace Services</h2>
              <div className='grid grid-cols-1 xl:grid-cols-2 gap-4'>
                {services.length != 0?
                  services.map((service:ServiceType)=>
                  
                  
                  (
                    <div className='rounded-lg border border-slate-200 p-4 space-y-3'>
                  <Service service={service} error={notify['removeService'].error} />
                    {!showEditServiceForm &&<button onClick={()=>setShowEditServiceForm(service.id)} className='bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer'>Edit</button>}
                    <button onClick={()=>handleRemoveService(service.id)} className='bg-red-50 text-red-600 px-4 py-2 rounded-lg text-sm hover:bg-red-100 cursor-pointer'>Remove</button>

                    {showEditServiceForm == service.id && 
                      (
                    
                              <form  className="mt-4 space-y-3" onSubmit={(e)=>handleEditService(e,service.id)}>
                            <h3>Service Name:</h3>
                            <input  className='w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-blue-500 outline-none' value={editServiceName} onChange={(e)=>setEditServiceName(e.target.value)}/>
                            <h3>Team:</h3>
                            <select className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700" value={editTeam} onChange={(e) => setEditTeam(e.target.value)}>
                  
                  <option value="">Select a team...</option>
                  {teams && teams.map((t:TeamType)=><option value={t.name}>{t.name}</option>)}
                  </select>
                  <button className='bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer'>Edit</button>
                  <button onClick={()=>setShowEditServiceForm("")} className='bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer' type='button'>Cancel</button>
                  {notify['editService'].error!=""&&<h3 className='text-red-500 text-center'>{notify['editService'].error}</h3>}
                  {notify['editService'].success&&<h3 className='text-green-500 text-center'>{notify['editService'].success}</h3>}
                        </form>
                        

                      )}
                      </div>
                  )) : <h3 className="text-center text-sm text-slate-500 py-6">not service found.</h3>}
              </div>
              <div className='mt-5'>
                {!showServiceForm&&<button className='bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer' onClick={()=>setShowServiceForm(!showServiceForm)}>Create</button>}
                
                {showServiceForm&&
                (
                  <form  className="mt-4 space-y-3"  onSubmit={(e)=>handleCreateService(e)}>
                      <h3>Service Name:</h3>
                      <input  className='w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-blue-500 outline-none' value={serviceName} onChange={(e)=>setServiceName(e.target.value)}/>
                      <h3>Team:</h3>
                      <select className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700" value={team} onChange={(e) => setTeam(e.target.value)}>
            
            <option value="">Select a team...</option>
            {teams && teams.map((t:TeamType)=><option value={t.name}>{t.name}</option>)}
            </select>
            <button className='	bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer'>Create</button>
            {notify['createService'].error!=""&&<h3 className='text-red-500 text-center'>{notify['createService'].error}</h3>}
                  </form>
                )}
                 {notify['createService'].success&&<h3 className='text-green-500 text-center'>{notify['createService'].success}</h3>}
              </div>
            </div>
            <div className='bg-white rounded-xl border border-slate-200 shadow-sm p-6'>
              <h2 className='text-xl font-semibold text-slate-800 mb-5'>Manage Workspace Incidents</h2>
              <div className='flex flex-col gap-4'>
                  {incidents && incidents.items.length != 0 ? incidents.items.map((incident:IncidentType)=>
                  {
                    return(<div className='rounded-xl border border-slate-200 p-5 shadow-sm'> 
                  <Incident incident={incident} /></div>)}):<h3 className="text-center text-sm text-slate-500 py-6">no incident found.</h3>}

               
              </div>
              {incidents && incidents.nextCursor != null && (<button disabled={loading} onClick={()=>{
                setLoading(true)
                getIncidents(incidents.nextCursor)}}>{loading?"Loading...":"Load More"}</button>)} 

            </div>
            <div className='bg-white rounded-xl border border-slate-200 shadow-sm p-6'>
              <h2 className='text-xl font-semibold text-slate-800 mb-5'>Add Users To Workspace</h2>
              <form className="mt-4 space-y-3"  onSubmit={(e)=>{handlejoin(e)}}>
                <h3>Email:</h3>
                <input className='w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-blue-500 outline-none' type='email' value={email} onChange={(e)=>setEmail(e.target.value)}/>
                <button className='	bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer'>Add</button>
                {notify['handleJoin'].error!=""&&<h3 className='text-red-500 text-center'>{notify['handleJoin'].error}</h3>}
                  {notify['handleJoin'].success&&<h3 className='text-green-500 text-center'>{notify['handleJoin'].success}</h3>}
              </form>
            </div>
            {notify["defaultError"].error && <h3 className="text-red-500 text-center">{notify["defaultError"].error}</h3>}
    </section>
    
    </>
  )
}

export default WorkspaceAdminPanel