import React, { useEffect, useState } from 'react'
import Footer from './Footer'
import Navbar from './Navbar'
import { useNavigate } from 'react-router-dom'
import { useAuth } from './AuthContext'
import User from './User'
import Team from './TeamType'
import Service from './Service'
import Incident from './Incident'



import type { ProfileType } from './ProfileType'
const WorkspaceAdminPanel = ({profile}:{profile:ProfileType}) => {
  const [users,setUsers]= useState([])
  const [teams,setTeams] = useState([])
  const [services,setServices] = useState([])
  const [showServiceForm,setShowServiceForm] = useState(false)
  const navigate = useNavigate()
  const {token,logout} = useAuth()
  const [showTeamForm,setShowTeamForm] = useState(false)
  const [incidents,setIncidents] = useState({items:[],nextCursor: null})
  const [editTeamName,setEditTeamName] = useState("")
  const [teamName,setTeamName] = useState("")
  const [showEditTeamForm,setShowEditTeamForm] = useState("")
  const [team,setTeam] = useState("")
  const [editTeam,setEditTeam] = useState("")
  const [serviceName,setServiceName] = useState("")
  const [editServiceName,setEditServiceName] = useState("")
  const [loading,setLoading] = useState(false)
  const [notify,setNotify]= useState({"createTeam":{"error":"","success":""},"editTeam":{"error":"","success":""},"createService":{"error":"","success":""},"editService":{"error":"","success":""},"removeService":{"error":"","success":""},"removeTeam":{"error":"","success":""},"editIncident":{"error":"","success":""},"handleJoin":{"error":"","success":""}})
  const [showEditServiceForm,setShowEditServiceForm] = useState("")
  const [email,setEmail] = useState("")
  const getIncidents=async(cursor)=>
    { setLoading(true) 
      const requestOptions = 
      {
        method:'GET',
        headers:
        {
          'Content-Type':'application/json',
          Authorization:`Bearer ${token}`
        }
      }
      try{
        const params = new URLSearchParams({size:"10"
        })
        if(cursor) params.set("cursor",cursor)
        const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/incidents?${params}`,requestOptions)
        if(res.status == 401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {
              const data  = await res.json()
              setIncidents(prev=>({items:cursor?
                [...prev.items,...data.items]
                : data.items,
                nextCursor:data.nextCursor}))
                
       
          }
      }catch(err)
      {
        console.log(err)
      }finally
      {
        setLoading(false)
      }
    }
  const handlejoin = async(e)=>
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

          throw new Error()
        }
      }
      catch(err)
      {
        setNotify(prev=> ({...prev,handleJoin:{"error":"user already in the workspace or not found","success":""}}))

        console.log(err)
      }
    }
  const handleRemoveService = async(e,id)=>{
    e.preventDefault()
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

            setServices((prev)=>prev.filter((s)=>s.id != id && s ))
            setShowEditServiceForm("")
       
          }
          else
          {
            setNotify(prev=> ({...prev,removeService:{"error":"service bounded to incidents","success":""}}))
            return;
          }
        }
        catch(err)
        
        {
          console.log(err)
        }
  }
  const handleEditService = async(e,id)=>
    {
      e.preventDefault()
      const editedTeam = teams.find((t)=>t.name==editTeam&&t)?.id
      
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
            setServices((prev)=>prev.map((s)=>s.id == service.id? service : s ))
            setNotify(prev=> ({...prev,editService:{"error":"","success":"service has been Edited"}}))
            setShowEditServiceForm("")
            setEditServiceName("")
            setEditTeam("")
          }
        
          else
        {            setNotify(prev=> ({...prev,editService:{"error":"something wrong with editing service","success":""}}))

  
        }
      }
        catch(err)
        
        {
          console.log(err)
        }
    }
  const handleCreateService = async(e)=>
    {
      e.preventDefault()
      const editedTeam = teams.find((t)=>t.name==team&&t)?.id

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
            setServices((prev)=>[...prev,service])
            setNotify(prev=> ({...prev,createService:{"error":"","success":"service has been created"}}))

            setShowServiceForm(false)
            setServiceName("")
            setTeam(null)
          }
          else
          {
                     setNotify(prev=> ({...prev,createService:{"error":"something wrong with creating service","success":""}}))
          }
        }
        catch(err)
        
        {
          console.log(err)
        }
    }
  const handleEditTeam = async(e,id)=>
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
          setTeams((prev)=>prev.map((t)=>t.id == team.id? team:t))
        setNotify(prev=> ({...prev,editTeam:{"error":"","success":"Team has been edited"}}))
          setEditTeamName("")
          setShowEditTeamForm("")
        }
        else
        {
          setNotify(prev=> ({...prev,editTeam:{"error":"something wrong with editing team","success":""}}))
        }
      }
      catch(err)
      
      {
        console.log(err)
      }
    }
  const handleCreateTeam = async(e)=>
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
              setTeams((prev)=>[...prev,team])
              setNotify(prev=> ({...prev,createTeam:{"error":"","success":"Team has been created"}}))
              setTeamName("")
              setShowTeamForm(false)
  
            }
            else
            {
              setNotify(prev=> ({...prev,createTeam:{"error":"something wrong with creating team","success":""}}))
             
            }
          }
          catch(err)
          
          {
            console.log(err)
          }
    }
    const handleRemoveTeam = async(e,id)=>
      {
        e.preventDefault() 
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
                setTeams((prev)=>prev.filter((t)=>t.id != id && t))

    
              }
              else
              {
              
                  setNotify(prev=> ({...prev,removeTeam:{"error":"team bounded to incidents","success":""}}))
                  return;
                
              }
            
            }
            catch(err)
            
            {
              console.log(err)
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
        }
        catch(err)
        
        {
          console.log(err)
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
          }
          catch(err)
          
          {
            console.log(err)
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
            setUsers(us.filter((user)=>user.role != "WORKSPACEADMIN"))

          }
        }
        catch(err)
        
        {
          console.log(err)
        }
        }
        getUsers()
        getTeams()
        getServices()
        getIncidents(null)
    },[])
    useEffect(()=>
      {
          const timer = setTimeout(() => {
            setNotify({"createTeam":{"error":"","success":""},"editTeam":{"error":"","success":""},"createService":{"error":"","success":""},"editService":{"error":"","success":""},"removeService":{"error":"","success":""},"removeTeam":{"error":"","success":""},"editIncident":{"error":"","success":""},"handleJoin":{"error":"","success":""}})

              }, 2000);
          
          return () => clearTimeout(timer);
      
      },[notify])
  
  return (
    <>
    <Navbar profile={profile}/>
    <section className='workspace-admin-panel'>
            <h1 className='workspace-admin-title'>Workspace Admin Panel</h1>
            <div className='manage-members-container'>
              <h2 className='manage-members-title'>Manage Workspace Users</h2>
              <div className='users'>
                {users.length != 0 ? users.map((user)=><User  profile={profile} user={user} setUsers={setUsers}/> ):<h2 className='notfound'>no user found.</h2>}
              </div>
            </div>
            <div className='manage-teams-container'>
              <h2 className='manage-teams-title'>Manage Workspace Teams</h2>
              <div className='teams-container'>
             
                {teams.length != 0?
                  teams.map((team)=> (
                    <div className='team'>
                  <Team team={team} error={notify['removeTeam'].error}/>
                  {!showEditTeamForm&& <button onClick={()=>setShowEditTeamForm(team.id)}>Edit</button>}

                  <button onClick={(e)=>handleRemoveTeam(e,team.id)}>Remove</button>

                  {showEditTeamForm == team.id &&(

                    <form onSubmit={(e)=>handleEditTeam(e,team.id)}>
                      <h3>Team Name:</h3>
                      <input value={editTeamName} onChange={(e)=>setEditTeamName(e.target.value)}/>
                      <button>Edit</button>
                      <button onClick={()=>setShowEditTeamForm("")} type='button' className='red-btn'>Cancel</button>
                      {notify['editTeam'].error!=""&&<h3 className='error'>{notify['editTeam'].error}</h3>}
                      {notify['editTeam'].success&&<h3 className='success'>{notify['editTeam'].success}</h3>}
                    </form>
                  )}
                  </div>
                  )) : <h3 className='notfound'>not team found.</h3>}
                  
              </div>
              <div className='team-create-container'>
                {!showTeamForm&&<button onClick={()=>setShowTeamForm(!showTeamForm)}>Create</button>}
                
                {showTeamForm&&
                (
                  <form onSubmit={(e)=>handleCreateTeam(e)}>
                  <h3>Team name:</h3>
                  <input value={teamName} onChange={(e)=>setTeamName(e.target.value)}/>
                  <button>Create</button>
                  {notify['createTeam'].error!=""&&<h3 className='error'>{notify['createTeam'].error}</h3>}
                  {notify['createTeam'].success&&<h3 className='success'>{notify['createTeam'].success}</h3>}
                </form>
                )}
              </div>
              <div>
             
              </div>
            </div>
            <div className='manage-services-container'>
              <h2 className='manage-services-title'>Manage Workspace Services</h2>
              <div className='services-container'>
                {services.length != 0?
                  services.map((service)=>
                  
                  
                  (
                    <div className='service'>
                  <Service service={service} error={notify['removeService'].error} />
                    {!showEditServiceForm &&<button onClick={()=>setShowEditServiceForm(service.id)}>Edit</button>}
                    <button onClick={(e)=>handleRemoveService(e,service.id)}>Remove</button>

                    {showEditServiceForm == service.id && 
                      (
                    
                              <form onSubmit={(e)=>handleEditService(e,service.id)}>
                            <h3>Service Name:</h3>
                            <input value={editServiceName} onChange={(e)=>setEditServiceName(e.target.value)}/>
                            <h3>Team:</h3>
                            <select value={editTeam} onChange={(e) => setEditTeam(e.target.value)}>
                  
                  <option value="">Select a team...</option>
                  {teams && teams.map((t)=><option value={t.name}>{t.name}</option>)}
                  </select>
                  <button>Edit</button>
                  <button onClick={()=>setShowEditServiceForm("")} className='red-btn' type='button'>Cancel</button>
                  {notify['editService'].error!=""&&<h3 className='error'>{notify['editService'].error}</h3>}
                  {notify['editService'].success&&<h3 className='success'>{notify['editService'].success}</h3>}
                        </form>
                        

                      )}
                      </div>
                  )) : <h3 className='notfound'>not service found.</h3>}
              </div>
              <div className='services-create-container'>
                {!showServiceForm&&<button onClick={()=>setShowServiceForm(!showServiceForm)}>Create</button>}
                
                {showServiceForm&&
                (
                  <form onSubmit={(e)=>handleCreateService(e)}>
                      <h3>Service Name:</h3>
                      <input value={serviceName} onChange={(e)=>setServiceName(e.target.value)}/>
                      <h3>Team:</h3>
                      <select value={team} onChange={(e) => setTeam(e.target.value)}>
            
            <option value="">Select a team...</option>
            {teams && teams.map((t)=><option value={t.name}>{t.name}</option>)}
            </select>
            <button>Create</button>
            {notify['createService'].error!=""&&<h3 className='error'>{notify['createService'].error}</h3>}
   {notify['createService'].success&&<h3 className='success'>{notify['createService'].success}</h3>}
                  </form>
                )}
              </div>
            </div>
            <div className='incidents-container workspace-incidents'>
              <h2 className='workspace-admin-incidents-title'>Manage Workspace Incidents</h2>
              <div className='incidents'>
                  {incidents && incidents.items.length != 0 ? incidents.items.map((incident)=><Incident incident={incident} />):<h3 className='notfound'>no incident found.</h3>}

               
              </div>
              {incidents && incidents.nextCursor != null && (<button disabled={loading} onClick={()=>getIncidents(incidents.nextCursor)}>{loading?"Loading...":"Load More"}</button>)} 

            </div>
            <div className='adding-user-workspace'>
              <h2>Add Users To Workspace</h2>
              <form onSubmit={(e)=>{handlejoin(e)}}>
                <h3>Email:</h3>
                <input type='email' value={email} onChange={(e)=>setEmail(e.target.value)}/>
                <button>Add</button>
                {notify['handleJoin'].error!=""&&<h3 className='error'>{notify['handleJoin'].error}</h3>}
                  {notify['handleJoin'].success&&<h3 className='success'>{notify['handleJoin'].success}</h3>}
              </form>
            </div>
    </section>
    <Footer profile={profile}/>
    </>
  )
}

export default WorkspaceAdminPanel