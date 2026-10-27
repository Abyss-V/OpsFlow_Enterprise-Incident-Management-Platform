import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom"
import { useAuth } from "./AuthContext";
import type { IncidentType } from "./IncidentType";
import { readApiError } from './utils/apiError'
const Incident = ({incident}:{incident:IncidentType}) => {
  const navigate = useNavigate()
  const {token,logout} = useAuth()
  const [showserviceEdit,setShowServiceEdit] = useState("")
  const [services,setServices] = useState([])
  const [service,setService] = useState("")
  const [notify,setNotify]= useState({"serviceChange":{"error":"","success":""},"defaultError":{"error":"","success":""}})
  const severity= {
    "CRITICAL":"#880808",
    "MEDIUM":"#FFBF00",
    "LOW":"#50C878",
    "HIGH":"#CC5500"
  }
  const status = {
    "CLOSED":"#880808",
    "OPEN":"#FFBF00",
    "SOLVED":"#50C878"
  }
  const endpoint = window.location.pathname;
  const handleServiceChange= async(e)=>
    {
      e.preventDefault()
      const requestOptions = 
      {
          method:'POST',
          headers:{'Content-Type':'application/text',Authorization:`Bearer ${token}`},
          body: service
      }
      try{
      const res = await fetch(`http://localhost:8080/api/workspaces/${incident.workspace}/incidents/${incident.id}/reclassify`,requestOptions)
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
          const res = await fetch(`http://localhost:8080/api/workspaces/${incident.workspace}/services`,requestOptions)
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
        getServices()
    },[])
  return (
    <div className="incident">
      
      <h3><span>id:</span> {incident.id}</h3>
    <h3><span>Team title:</span> {incident.title}</h3>
    <h3 style={{color:status[incident.status]}}><span>status:</span> {incident.status}</h3>
    <h3><span>workspace Id:</span> {incident.workspace}</h3>
    <h3><span>reporter Id:</span> {incident.reporter}</h3>
    <h3><span>service Id:</span> {incident.service}</h3>
    {incident.owner&& <h3><span>owner Id:</span> {incident.owner}</h3>}
    <h3><span>assigned team Id:</span> {incident.assignedTeam}</h3>
    <h3 style={{color:severity[incident.priority]}}><span>priority:</span> {incident.priority}</h3>
    {incident.closedAt && <h3><span>closedAt:</span> {incident.closedAt}</h3>}
    {incident.resolvedAt &&<h3><span>resolvedAt:</span> {incident.resolvedAt}</h3>}
    <h3><span>CreatedAt:</span> {incident.createdAt}</h3>
    {incident.resolvedAt && endpoint != "/workspaceadminpanel" &&<button onClick={()=>navigate(`/${incident.workspace}/${incident.id}/showsolution`)}>show solution</button>}
    {!showserviceEdit && endpoint == "/workspaceadminpanel" && <button onClick={()=>setShowServiceEdit(incident.id)}>Edit</button>}
    {
      showserviceEdit && endpoint == "/workspaceadminpanel" && (
        <form onSubmit={(e)=>handleServiceChange(e)}>
          <h3>Service</h3>
          <select value={service} onChange={(e)=>setService(e.target.value)}>
            <option value="">Select Service...</option>
            {services && services.map((service)=><option value={service.name}>{service.name}</option>)}
          </select>
   
          <button>Edit</button>
          {notify['serviceChange'].error!=""&&<h3 className='error'>{notify['serviceChange'].error}</h3>}

        </form>
      )
    }
    </div>
  )
}

export default Incident