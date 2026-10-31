

import { useEffect, useState } from "react"
import Navbar from "./Navbar"
import { useAuth } from "./useAuth"
import { useNavigate } from "react-router-dom"
import Incident from "./Incident"
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
import type { ServiceType } from "./ServiceType"
import type { IncidentsType } from "./IncidentsType"
import type { IncidentType } from "./IncidentType"
import { API_BASE_URL } from "../config"
const IncidentPanel = ({profile}:{profile:ProfileType}) => {
    const {token,logout} = useAuth()
    const [incidents,setIncidents] = useState<IncidentsType>({items:[],nextCursor:''})
    const [showEdit,setShowEdit] = useState("")
    const navigate = useNavigate()
    const [services,setServices] = useState<Array<ServiceType>>([])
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
    const handleCloseIncident = async(id:string)=>
      {
  
        const requestOptions = 
        {
            method:'PUT',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
        }
        try{
          const res = await fetch(`${API_BASE_URL}/api/workspaces/${profile.workspace}/incidents/${id}/close`,requestOptions)
        if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {
            
            getIncidents("")
            setNotify((prev)=>({...prev,handleCloseIncident:{"error":"","success":"incident has been closed"}}))


          }
          else
          {
                            const message = await readApiError(res)

            setNotify((prev)=>({...prev,handleCloseIncident:{"error":message,"success":""}}))
          }
        }
        catch
        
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
    const handleEditIncident = async(e:React.FormEvent<HTMLFormElement>,id:string)=>
      {
        e.preventDefault()
        const requestOptions = 
        {
            method:'PUT',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
            body:JSON.stringify({title:editTitle,description:editDescription,severity:editSeverity})
        }
        try{
          const res = await fetch(`${API_BASE_URL}/api/workspaces/${profile.workspace}/incidents/${id}`,requestOptions)
        if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {
            
            getIncidents("")
            
            setNotify((prev)=>({...prev,handleEditIncident:{"error":"","success":"incident has been edited"}}))
            setShowEdit("")

          }
          else
          {
                            const message = await readApiError(res)

            setNotify((prev)=>({...prev,handleEditIncident:{"error":message,"success":""}}))
          }
        }
        catch
        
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
     const getIncidents=async(cursor:string | null)=>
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
        const res = await fetch(`${API_BASE_URL}/api/workspaces/${profile.workspace}/incidents?${params}`,requestOptions)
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
      }catch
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
    const handleCreateIncident = async(e:React.FormEvent<HTMLFormElement>)=>
      {
        e.preventDefault()
        const serviceId = services.find((s:ServiceType)=>s.name == service && s)?.id
        const requestOptions = 
        {
            method:'POST',
            headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
            body:JSON.stringify({title:title,description:description,severity:severity,service:serviceId})
        }
        try{
          const res = await fetch(`${API_BASE_URL}/api/workspaces/${profile.workspace}/incidents`,requestOptions)
        if(res.status==401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {
    
            getIncidents("")
            setNotify((prev)=>({...prev,createIncident:{"error":"","success":"incident has been created"}}))


          }
          else
          {
                             const message = await readApiError(res)

            setNotify((prev)=>({...prev,createIncident:{"error":message,"success":""}}))
          }
        }
        catch
        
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

          const res = await fetch(`${API_BASE_URL}/api/workspaces/${profile.workspace}/services`,requestOptions)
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
                setNotify(prev => ({
    ...prev,
    defaultError: {
      error: "Cannot connect to server",
      success: ""
    }
  }));
        }
        }
       
            getIncidents("")
            getServices()
      // Intentionally run on mount using initial values.
      // eslint-disable-next-line react-hooks/exhaustive-deps
      },[])
      useEffect(()=>
        {
            const timer = setTimeout(() => {
              setNotify({
                createIncident: { error: "", success: "" },
                handleEditIncident: { error: "", success: "" },
                handleCloseIncident: { error: "", success: "" },
                defaultError: { error: "", success: "" }
              })
  
                }, 2000);
            
            return () => clearTimeout(timer);
        
        },[notify])
  return (
    <>
        <Navbar profile={profile}/>

        <section className="ml-64 min-h-screen bg-slate-50 p-8 space-y-6">
          <h1 className="text-2xl font-bold text-slate-900">Incident Panel </h1>
            <div className="bg-white rounded-xl border border-slate-200 shadow-sm p-6">
                <h2 className="text-xl font-semibold text-slate-800 mb-5">Create Incidents</h2>
                <div>
                    <form  className='max-w-2xl space-y-4' onSubmit={(e)=>handleCreateIncident(e)}>
                        <h3 className='text-sm font-medium text-slate-700'>Title:</h3>
                        <input className='w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500' value={title} onChange={(e)=>setTitle(e.target.value)}/>
                        <h3 className='text-sm font-medium text-slate-700'>Description:</h3>
                        <textarea className="w-full min-h-28 rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500"  value={description} onChange={(e)=>setDescription(e.target.value)}/>
                        <h3 className='text-sm font-medium text-slate-700'>Severity:</h3>
                        <select className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700" value={severity} onChange={(e)=>setSeverity(e.target.value)}>
                        <option>select the severity...</option>
                          <option value="LOW">LOW</option>
                          <option value="MEDIUM">MEDIUM</option>
                          <option value="HIGH">HIGH</option>
                          <option value="CRITICAL">CRITICAL</option>
                        </select>
                        <h3 className='text-sm font-medium text-slate-700'>Service:</h3>
                        <select className="	w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700" value={service} onChange={(e)=>setService(e.target.value)}>
                          <option value="">select the service...</option>
                          {services && services.map((service:ServiceType)=><option value={service.name}>{service.name}</option>)}
                        </select>
                        {notify['createIncident'].error!=""&&<h3  className='text-red-500 text-center'>{notify['createIncident'].error}</h3>}
                        {notify['createIncident'].success&&<h3  className='text-green-500 text-center'>{notify['createIncident'].success}</h3>}
                        <button className="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer">Create</button>
                    </form>
                </div>
            </div>
            <div className="bg-white border border-slate-200 rounded-xl shadow-sm p-6 space-y-4">
            {incidents && incidents.items.length!=0?
      incidents.items.map((incident:IncidentType)=>
      
      {

      return(
        <div className="rounded-xl border border-slate-200 p-5 space-y-4">
      <Incident incident={incident}/>
      {showEdit==""&&<button onClick={()=>setShowEdit(incident.id)} className="bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer">Edit</button>}
      {
        showEdit == incident.id && (
          <form className='max-w-2xl space-y-4' onSubmit={(e)=>handleEditIncident(e,incident.id)}>
            <h3 className='text-sm font-medium text-slate-700'>Title:</h3>
                        <input className='w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500' value={editTitle} onChange={(e)=>setEditTitle(e.target.value)}/>
                        <h3 className='text-sm font-medium text-slate-700'>Description:</h3>
                        <textarea className="w-full min-h-28 rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500" value={editDescription} onChange={(e)=>setEditDescription(e.target.value)} />
                        <h3 className='text-sm font-medium text-slate-700'>Severity:</h3>
                        <select className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700" value={editSeverity} onChange={(e)=>setEditSeverity(e.target.value)}>
                        <option>select the severity...</option>
                          <option value="LOW">LOW</option>
                          <option value="MEDIUM">MEDIUM</option>
                          <option value="HIGH">HIGH</option>
                          <option value="CRITICAL">CRITICAL</option>
                        </select>
            <button className="bg-slate-100 text-slate-700 px-4 py-2 rounded-xl text-sm hover:bg-slate-200 cursor-pointer">Edit</button>
          </form>
        )
      }
      {!["SOLVED","CLOSED"].includes(incident.status) &&(<button onClick={()=>{handleCloseIncident(incident.id)}} className="bg-red-50 text-red-600 px-4 py-2 rounded-lg text-sm hover:bg-red-100 cursor-pointer">Close</button>)}</div>)}):<h2 className="text-center text-sm text-slate-500 py-6">No incident found.</h2> }

            </div>
            {incidents.nextCursor !== null && (<button disabled={loading} onClick={()=>getIncidents(incidents.nextCursor)} className="mt-4 bg-white border border-slate-300 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-100 cursor-pointer disabled:opacity-50">{loading?"Loading...":"Load More"}</button>)}
        {notify["defaultError"].error && <h3  className="text-red-500 text-center">{notify["defaultError"].error }</h3>}
        </section>
        
    
    </>
  )
}

export default IncidentPanel