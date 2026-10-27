

import { useEffect, useState } from "react"
import Footer from "./Footer"
import Navbar from "./Navbar"
import { useAuth } from "./AuthContext"
import { useNavigate } from "react-router-dom"
import Incident from "./Incident"
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
const IncidentPanel = ({profile}:{profile:ProfileType}) => {
    const {token,logout} = useAuth()
    const [incidents,setIncidents] = useState({items:[],nextCursor: null})
    const [showEdit,setShowEdit] = useState("")
    const navigate = useNavigate()
    const [services,setServices] = useState([])
 const [notify, setNotify] = useState({
  createIncident: { error: "", success: "" },
  handleEditIncident: { error: "", success: "" },
  handleCloseIncident: { error: "", success: "" },
  defaultError: { error: "", success: "" }
});
    const [title,setTitle] = useState("")
    const [description,setDescription] = useState("")
    const [severity,setSeverity] = useState("")
    const [service,setService] = useState("")
    const [editTitle,setEditTitle] = useState("")
    const [editDescription,setEditDescription] = useState("")
    const [editSeverity,setEditSeverity] = useState("")
    const [loading,setLoading] = useState(false)
    const handleCloseIncident = async(e,id)=>
      {
        e.preventDefault()
        const requestOptions = 
        {
            method:'PUT',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
        }
        try{
          const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/incidents/${id}/close`,requestOptions)
        if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {
            
            getIncidents(null)
            setNotify((prev)=>({...prev,handleCloseIncident:{"error":"","success":"incident has been closed"}}))


          }
          else
          {
                            const message = await readApiError(res)

            setNotify((prev)=>({...prev,handleCloseIncident:{"error":message,"success":""}}))
          }
        }
        catch(err)
        
        {
               setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  }));
        }
      }
    const handleEditIncident = async(e,id)=>
      {
        e.preventDefault()
        const requestOptions = 
        {
            method:'PUT',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
            body:JSON.stringify({title:editTitle,description:editDescription,severity:editSeverity})
        }
        try{
          const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/incidents/${id}`,requestOptions)
        if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {
            
            getIncidents(null)
            
            setNotify((prev)=>({...prev,handleEditIncident:{"error":"","success":"incident has been edited"}}))
            setShowEdit("")

          }
          else
          {
                            const message = await readApiError(res)

            setNotify((prev)=>({...prev,handleEditIncident:{"error":message,"success":""}}))
          }
        }
        catch(err)
        
        {
                 setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  }));
        }
      }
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
          else
            {
                               const message = await readApiError(res)
        setNotify(prev=> ({...prev,defaultError:{"error":message,"success":""}}))

            }
      }catch(err)
      {
            setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  }));
      }finally
      {
        setLoading(false)
      }
    }
    const handleCreateIncident = async(e)=>
      {
        e.preventDefault()
        const serviceId = services.find((s)=>s.name == service && s)?.id
        const requestOptions = 
        {
            method:'POST',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
            body:JSON.stringify({title:title,description:description,severity:severity,service:serviceId})
        }
        try{
          const res = await fetch(`http://localhost:8080/api/workspaces/${profile.workspace}/incidents`,requestOptions)
        if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {
    
            getIncidents(null)
            setNotify((prev)=>({...prev,createIncident:{"error":"","success":"incident has been created"}}))


          }
          else
          {
                             const message = await readApiError(res)

            setNotify((prev)=>({...prev,createIncident:{"error":message,"success":""}}))
          }
        }
        catch(err)
        
        {
                 setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  }));
        }
      }
    
    useEffect(()=>{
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
                setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  }));
        }
        }
       
            getIncidents(null)
            getServices()
      },[])
  
  return (
    <>
        <Navbar profile={profile}/>

        <section className="create-incident-section">
          <h1>Incident Panel </h1>
            <div className="incident-panel">
                <h2>Create Incidents</h2>
                <div className="create-incident-form">
                    <form onSubmit={(e)=>handleCreateIncident(e)}>
                        <h3>Title:</h3>
                        <input value={title} onChange={(e)=>setTitle(e.target.value)}/>
                        <h3>Description:</h3>
                        <textarea value={description} onChange={(e)=>setDescription(e.target.value)}/>
                        <h3>Severity:</h3>
                        <select value={severity} onChange={(e)=>setSeverity(e.target.value)}>
                        <option>select the severity...</option>
                          <option value="LOW">LOW</option>
                          <option value="MEDIUM">MEDIUM</option>
                          <option value="HIGH">HIGH</option>
                          <option value="CRITICAL">CRITICAL</option>
                        </select>
                        <h3>Service:</h3>
                        <select value={service} onChange={(e)=>setService(e.target.value)}>
                          <option value="">select the service...</option>
                          {services && services.map((service)=><option value={service.name}>{service.name}</option>)}
                        </select>
                        {notify['createIncident'].error!=""&&<h3 className='error'>{notify['createIncident'].error}</h3>}
                        {notify['createIncident'].success&&<h3 className='success'>{notify['createIncident'].success}</h3>}
                        <button>Create</button>
                    </form>
                </div>
            </div>
            <div className="create-incident-incidents">
            {incidents && incidents.items.length!=0?
      incidents.items.map((incident)=>
      
      {

      return(
        <div className="incident">
      <Incident incident={incident}/>
      {showEdit==""&&<button onClick={()=>setShowEdit(incident.id)}>Edit</button>}
      {
        showEdit == incident.id && (
          <form onSubmit={(e)=>handleEditIncident(e,incident.id)}>
            <h3>Title:</h3>
                        <input value={editTitle} onChange={(e)=>setEditTitle(e.target.value)}/>
                        <h3>Description:</h3>
                        <textarea value={editDescription} onChange={(e)=>setEditDescription(e.target.value)} />
                        <h3>Severity:</h3>
                        <select value={editSeverity} onChange={(e)=>setEditSeverity(e.target.value)}>
                        <option>select the severity...</option>
                          <option value="LOW">LOW</option>
                          <option value="MEDIUM">MEDIUM</option>
                          <option value="HIGH">HIGH</option>
                          <option value="CRITICAL">CRITICAL</option>
                        </select>
            <button>Edit</button>
          </form>
        )
      }
      {!["SOLVED","CLOSED"].includes(incident.status) &&(<button onClick={(e)=>{handleCloseIncident(e,incident.id)}}>Close</button>)}</div>)}):<h2 className='notfound'>No incident found.</h2> }

            </div>
            {incidents.nextCursor !== null && (<button disabled={loading} onClick={()=>getIncidents(incidents.nextCursor)}>{loading?"Loading...":"Load More"}</button>)}
        {notify["defaultError"].error && <h3 className="error">{notify["defaultError"].error }</h3>}
        </section>
        <Footer profile={profile}/>
    
    </>
  )
}

export default IncidentPanel