import React, { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useAuth } from './AuthContext'
import Navbar from './Navbar'
import Footer from './Footer'
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
const ShowSolution = ({profile}:{profile:ProfileType}) => {
    const {id,incidentId} = useParams()
    const {token,logout} = useAuth()
    const navigate = useNavigate()
    const [error,setError] = useState("")
    const [incident,setIncident] = useState(null)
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
                      else{
                                        const message = await readApiError(res)

                                    setError(message)

                      }
                  }catch(err)
                  {
                                    setError("Something wrong with server")
                  }
            }
            getIncident()
        
    },[])
  return (
    <>
    <Navbar profile={profile}/>
    
        {incident&&(
            <div className='solution-container'>
                <h1>Solution</h1>
        <div className='solution'>
        <h3><span>Incident Id:</span> {incident.id}</h3>
        <h3><span>Incident Title:</span> {incident.title}</h3>
        <h3><span>Incident Description:</span><br></br><br></br><span className='description'>{incident.description}</span></h3>
        <h3><span>Incident Status:</span> {incident.status}</h3>
        <h3><span>Incident Solver:</span> {incident.owner}</h3>
        <h3><span>Incident Reporter:</span> {incident.reporter}</h3>
        <h3><span>Incident Service:</span> {incident.service}</h3>
        <h3><span>Incident Team:</span> {incident.assignedTeam}</h3>
        <h3><span>Incident Solution:</span><br></br><br></br><span className='resolution'>{incident.resolution}</span></h3>
        <h3><span>Incident ResolvedAt:</span> {incident.resolvedAt}</h3>
        <h3><span>Incident createdAt:</span> {incident.createdAt}</h3>
        </div>
        </div>
        )}
        {error&&<h3 className="error">{error}</h3>}
    <Footer profile={profile}/>
    </>
  )
}

export default ShowSolution