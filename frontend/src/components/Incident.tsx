import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom"
import { useAuth } from "./useAuth";
import type { IncidentType } from "./IncidentType";
import { readApiError } from './utils/apiError'
import type { ServiceType } from "./ServiceType";
import { API_BASE_URL } from "../config";
const Incident = ({incident}:{incident:IncidentType}) => {
  const navigate = useNavigate()
  const {token,logout} = useAuth()
  const [showserviceEdit,setShowServiceEdit] = useState("")
  const [services,setServices] = useState<Array<ServiceType>>([])
  const [service,setService] = useState("")
  const [notify,setNotify]= useState({"serviceChange":{"error":"","success":""},"defaultError":{"error":"","success":""}})

  const endpoint = window.location.pathname;
  const handleServiceChange= async(e:React.FormEvent<HTMLFormElement>)=>
    {
      e.preventDefault()
      const requestOptions = 
      {
          method:'POST',
          headers:{'Content-Type':'application/text',Authorization:`Bearer ${token}`},
          body: service
      }
      try{
      const res = await fetch(`${API_BASE_URL}/api/workspaces/${incident.workspace}/incidents/${incident.id}/reclassify`,requestOptions)
    if(res.status==401)
      {
        logout()
        navigate("/")
        return;
      }
    if(res.ok)
      {

        window.location.reload()

      }
    else
    {       const message = await readApiError(res)
   
      setNotify(prev=> ({...prev,serviceChange:{"error":message,"success":""}}))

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
  useEffect(()=>
    {
      const getServices = async()=>
        {
          const requestOptions = 
          {
              method:'GET',
              headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`},
          }
          try{
          const res = await fetch(`${API_BASE_URL}/api/workspaces/${incident.workspace}/services`,requestOptions)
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
            setShowServiceEdit("")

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
        getServices()
    // Intentionally run on mount using initial values.
    // eslint-disable-next-line react-hooks/exhaustive-deps
    },[])
    useEffect(()=>
      {
          const timer = setTimeout(() => {
            setNotify({"serviceChange":{"error":"","success":""},"defaultError":{"error":"","success":""}})

              }, 2000);
          
          return () => clearTimeout(timer);
      
      },[notify])
  return (
    <div className="space-y-4">
      <div className="flex items-start justify-between gap-4">
      <div className="min-w-0">
        <h3 className="text-lg font-semibold text-slate-900">{incident.title}</h3>
        <p className="mt-2 text-sm text-slate-500">
        {incident.status} · {incident.service} · {incident.createdAt}
        </p>
        </div>
      


    <h3 className={`shrink-0 rounded-full px-3 py-1 text-xs font-semibold ${
incident.priority === "CRITICAL" ? "bg-red-100 text-red-700" :
incident.priority === "HIGH" ? "bg-orange-100 text-orange-700" :
incident.priority === "MEDIUM" ? "bg-amber-100 text-amber-700" :
"bg-green-100 text-green-700"

    }`}> {incident.priority}</h3>
    </div>
    <div className="grid grid-cols-1 sm:grid-cols-2 gap-x-6 gap-y-2 border-t border-slate-100 pt-4 text-xs text-slate-500">
    <p>Incident ID: {incident.id}</p>
  <p>Workspace: {incident.workspace}</p>
  <p>Reporter: {incident.reporter}</p>
  <p>Assigned Team: {incident.assignedTeam}</p>
  {incident.owner && <p>Owner: {incident.owner}</p>}
  {incident.closedAt && <p>Closed: {incident.closedAt}</p>}
  {incident.resolvedAt && <p>Resolved: {incident.resolvedAt}</p>}
    </div>

    {incident.resolvedAt && endpoint != "/workspaceadminpanel" &&<button className="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer" onClick={()=>navigate(`/${incident.workspace}/${incident.id}/showsolution`)}>show solution</button>}
    {!showserviceEdit && endpoint == "/workspaceadminpanel" && <button className="bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer" onClick={()=>setShowServiceEdit(incident.id)}>Edit</button>}
    {
      showserviceEdit && endpoint == "/workspaceadminpanel" && (
        <form className="flex flex-col gap-3 mt-4" onSubmit={(e)=>handleServiceChange(e)}>
          <h3>Service</h3>
          <select className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm" value={service} onChange={(e)=>setService(e.target.value)}>
            <option value="">Select Service...</option>
            {services && services.map((service:ServiceType)=><option value={service.name}>{service.name}</option>)}
          </select>
   
          <button className="bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm hover:bg-slate-200 cursor-pointer">Edit</button>
          {notify['serviceChange'].error!=""&&<h3 className='text-red-500 text-center'>{notify['serviceChange'].error}</h3>}

        </form>
      )
    }
    </div>
  )
}

export default Incident