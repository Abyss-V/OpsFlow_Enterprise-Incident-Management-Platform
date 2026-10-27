import React, { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useAuth } from './AuthContext'
import Navbar from './Navbar'
import Footer from './Footer'
import Team from './Team'
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
const Teams = ({profile}:{profile:ProfileType}) => {
    const {id} = useParams()
    const [teams,setTeams] = useState([])
    const {token,logout} = useAuth()
    const navigate = useNavigate()
    const [error,setError] = useState("")
    const [workspace,setWorkspace] = useState(null)
    useEffect(()=>
        {
            const getTeams = async()=>
                {
                    const requestOptions = 
                    {
                        method:'GET',
                        headers:{'Content-Type':'application/text',Authorization:`Bearer ${token}`}
                    }
                    try
                    {
                    const res =  await fetch(`http://localhost:8080/api/workspaces/${id}/teams`,requestOptions)
                    if(res.status==401)
                        {
                            logout()
                            navigate("/")
                            return;
                        }
                    if(res.ok)
                        {
                           const teamsJson = await res.json()
                           setTeams(teamsJson)
                    
                        }
                        else
                            {
                                                const message = await readApiError(res)
                                    setError(message)
                            }
                    }
                    catch(err)
                    {
                        setError("something wrong with the server")
                    }
                }
                const getWorkspace = async()=>
                    {
                        const requestOptions = 
                        {
                            method:'GET',
                            headers:{'Content-Type':'application/text',Authorization:`Bearer ${token}`}
                        }
                        try
                        {
                        const res =  await fetch(`http://localhost:8080/api/workspaces/${id}`,requestOptions)
                        if(res.status==401)
                            {
                                logout()
                                navigate("/")
                                return;
                            }
                        if(res.ok)
                            {
                               const workspaceJson = await res.json()
                               setWorkspace(workspaceJson)
                        
                            }
                            else
                                {
                                                    const message = await readApiError(res)
                                                    setError(message)

                                }
                        }
                        catch(err)
                        {
                            setError("something wrong with the server")
                        }
                    }
                    getTeams()
                    getWorkspace()
        },[])
  return (
    <>
    <Navbar profile={profile} />
    <div className='workspace-teams-container'>
        {workspace&& <h1><span>{workspace.name}</span> Teams</h1>}
        <div className='teams'>
        {teams && teams.length != 0 ? teams.map((team)=><Team team={team} error=""/>):<h3 className="text-center text-sm text-slate-500 py-6">teams not found.</h3>}
        </div>
        {error && <h3 className="error">{error}</h3>}
    </div>
    
    </>
  )
}

export default Teams