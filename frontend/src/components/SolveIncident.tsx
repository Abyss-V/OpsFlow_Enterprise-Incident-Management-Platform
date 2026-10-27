import React, { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useAuth } from './AuthContext'
import Navbar from './Navbar'
import Footer from './Footer'
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
const SolveIncident = ({profile}:{profile:ProfileType}) => {
    const {id,incidentId} = useParams()
    const {token,logout} = useAuth()
    const [incident,setIncident] = useState(null)
    const navigate = useNavigate()
    const [error,setError]= useState("")
    const [solution,setSolution] = useState("")

    const handleSolveIncident = async(e)=>
        {
            e.preventDefault()
            const requestOptions = 
            {
                method:"PUT",
                headers:{"Content-Type":"application/text",Authorization:`Bearer ${token}`},
                body: solution
            }
            try{

                const res = await fetch(`http://localhost:8080/api/workspaces/${id}/incidents/${incidentId}/solve`,requestOptions)
                if(res.status == 401)
                  {
                    logout()
                    navigate("/")
                    return;
                  }
                if(res.ok)
                  {
                      const incid  = await res.json()
                      setIncident(incid)
               
                  }
                  else
                    {
                                        const message = await readApiError(res)
                            setError(message)
                    }
              }catch(err)
              {
                setError("something wrong with the server")
              }
        }
    
useEffect(()=>{
    const getIncident = async()=>
        {
            const requestOptions = 
            {
                method:"GET",
                headers:{"Content-Type":"application/json",Authorization:`Bearer ${token}`}
            }
            try{

                const res = await fetch(`http://localhost:8080/api/workspaces/${id}/incidents/${incidentId}`,requestOptions)
                if(res.status == 401)
                  {
                    logout()
                    navigate("/")
                    return;
                  }
                if(res.ok)
                  {
                      const incid  = await res.json()
                      setIncident(incid)
               
                  }
              }catch(err)
              {
                console.log(err)
              }
        }
        getIncident()
    
},[])

  return (
    <>
    <Navbar profile={profile}/>
    <section className='solving-section'>
        <h1>Solve Incident</h1>
    <div className='solving-container'>
        {incident&&(
            <>
    <form onSubmit={(e)=>handleSolveIncident(e)}>
        <h3>
            <span>incident Id:</span> {incident.id}
        </h3>
        <h3>
            <span>incident Id:</span> {incident.title}
        </h3>

        <h3>
            <span>incident description:</span> {incident.description}
        </h3>
        <h3><span>Solution:</span></h3>
        <textarea value={solution} onChange={(e)=>setSolution(e.target.value)}/>
        
         
       
        <button>Solve</button>
    </form>
       {incident.resolution &&(
        <div>
        <p>{incident.resolution}</p>

        <h3>{incident.resolvedAt}</h3>
        </div>)}
        
        </>)}
    </div>
    {error && <h3 className="error">{error}</h3>}
    </section>
    <Footer profile={profile}/>
    </>
  )
}

export default SolveIncident