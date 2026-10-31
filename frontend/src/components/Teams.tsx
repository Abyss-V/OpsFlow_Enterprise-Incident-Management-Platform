import { API_BASE_URL } from "../config"
import  { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useAuth } from './useAuth'
import Navbar from './Navbar'
import Team from './Team'
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
import type { TeamType } from './TeamType'
import { type WorkspaceType } from './WorkspaceType'
const Teams = ({profile}:{profile:ProfileType}) => {
    const {id} = useParams()
    const [teams,setTeams] = useState<Array<TeamType>>([])
    const {token,logout} = useAuth()
    const navigate = useNavigate()
    const [error,setError] = useState("")
    const [workspace,setWorkspace] = useState<WorkspaceType>()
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
                    const res =  await fetch(`${API_BASE_URL}/api/workspaces/${id}/teams`,requestOptions)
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
                    catch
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
                        const res =  await fetch(`${API_BASE_URL}/api/workspaces/${id}`,requestOptions)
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
                        catch
                        {
                            setError("something wrong with the server")
                        }
                    }
                    getTeams()
                    getWorkspace()
        // Intentionally run on mount using initial values.
        // eslint-disable-next-line react-hooks/exhaustive-deps
        },[])
        useEffect(()=>
            {
                const timer = setTimeout(() => {
                  setError("")
      
                    }, 2000);
                
                return () => clearTimeout(timer);
            
            },[error])
  return (
    <>
    <Navbar profile={profile} />
    <div className='ml-64 min-h-screen bg-slate-50 p-8 space-y-6'>
        {workspace&& <h1 className='font-bold text-2xl text-slate-900 capitalize'>{workspace.name} Teams</h1>}
        <div className='space-y-4 p-6  bg-white border border-slate-200 shadow-sm rounded-xl w-full'>
        {teams && teams.length != 0 ? teams.map((team:TeamType)=><Team team={team} error=""/>):<h3 className="text-center text-sm text-slate-500 py-6">teams not found.</h3>}
        </div>
        {error && <h3 className="text-red-500 text-center">{error}</h3>}
    </div>
    
    </>
  )
}

export default Teams