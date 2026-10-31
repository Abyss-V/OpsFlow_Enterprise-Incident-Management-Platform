import { API_BASE_URL } from "../config"
import { useEffect, useState } from "react";
import { useAuth } from "./useAuth";
import { useNavigate } from "react-router-dom";
import { readApiError } from './utils/apiError'
import type { ProfileType } from './ProfileType'
import { type WorkspaceType } from "./WorkspaceType";
const Workspace = ({profile,workspace}:{profile:ProfileType,workspace?:string}) => {
  const [workspaceState,setWorkspaceState] = useState<WorkspaceType>()
  const [error,setError] = useState("")
  const {token} = useAuth()
  const navigate = useNavigate()

  
          useEffect(()=>
        {
            const timer = setTimeout(() => {
              setError("")
  
                }, 2000);
            
            return () => clearTimeout(timer);
        
        },[error])

    useEffect(()=>
      {
          const getworkspace = async()=>
            {
              const requestOptions = 
              {
                method:"GET",
                headers:
                {
                  "Content-Type":"application/json",
                  Authorization:`Bearer ${token}`
                }
              }
              try{
              const res = await fetch(`${API_BASE_URL}/api/workspaces/${workspace}`,requestOptions)
              if(res.ok)
                {
                  const data = await res.json();
                  setWorkspaceState(data)
                }
                else
                  {
                     const message = await readApiError(res)
setError(message)                  }
                  }catch
                  {
                    setError("something wrong with the server")
                  }
            }
            getworkspace()
      // Intentionally run on mount using initial values.
      // eslint-disable-next-line react-hooks/exhaustive-deps
      },[])
    if(workspace == null)
      {
        return <h2 className="text-center text-sm text-slate-500 py-4">No workspace found.</h2>
      }
  
  return (
    <div  className="space-y-3 min-w-0 text-sm text-slate-700 break-words [&_span]:font-semibold [&_span]:text-slate-500" >
      <h2><span>Workspace Id: </span>{workspaceState?.id}</h2>
      <h2><span>Workspace Name: </span>{workspaceState?.name}</h2>
      <h2><span>Company Name: </span>{workspaceState?.companyName}</h2>
      <h2><span>Company Email: </span>{workspaceState?.companyEmail}</h2>
      <h2><span>Company Country: </span>{workspaceState?.country}</h2>
      {(profile && profile.role != "PLATFORMADMIN") &&(<div className="space-y-4">
        <button className='	bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 cursor-pointer' hidden={!profile.verified?true:false} onClick={()=>navigate(`/${workspaceState?.id}`)} >Open</button>

        <h3><span>Status:</span> {profile.workspace && profile.verified == false ?"Unverified":profile.workspace == null?"Unjoined":"Verified"}</h3>
      </div>)}
      {error && <h3 className="text-center text-red-500">{error}</h3>}
      </div>
  )
}

export default Workspace