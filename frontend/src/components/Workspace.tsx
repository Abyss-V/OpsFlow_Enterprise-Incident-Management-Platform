import { useEffect, useState } from "react";
import { useAuth } from "./AuthContext";
import { useNavigate } from "react-router-dom";
import { readApiError } from './utils/apiError'
import type { ProfileType } from './ProfileType'
const Workspace = ({profile,workspace}:{profile:ProfileType,workspace?:String}) => {
  const [workspaceState,setWorkspaceState] = useState(null)
  const [error,setError] = useState("")
  const {token,logout} = useAuth()
  const navigate = useNavigate()

  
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
              const res = await fetch(`http://localhost:8080/api/workspaces/${workspace}`,requestOptions)
              if(res.ok)
                {
                  const data = await res.json();
                  setWorkspaceState(data)
                }
                else
                  {
                     const message = await readApiError(res)
setError(error)                  }
                  }catch(err)
                  {
                    setError("something wrong with the server")
                  }
            }
            getworkspace()
      },[])
    if(workspace == null)
      {
        return <h2 className="notfound">No workspace found.</h2>
      }
  return (
    <div className='workspace-container'>
      <h2><span>Workspace Id: </span>{workspaceState?.id}</h2>
      <h2><span>Workspace Name: </span>{workspaceState?.name}</h2>
      <h2><span>Workspace Email: </span>{workspaceState?.companyName}</h2>
      <h2><span>Workspace Email: </span>{workspaceState?.companyEmail}</h2>
      <h2><span>Workspace Country: </span>{workspaceState?.country}</h2>
      {(profile && profile.role != "PLATFORMADMIN") &&(<div>
        <button className='open-btn' hidden={!profile.verified?true:false} onClick={()=>navigate(`/${workspaceState.id}`)} >Open</button>

        <h3 className='status'><span>Status:</span> {profile.workspace && profile.verified == false ?"Unverified":profile.workspace == null?"Unjoined":"Verified"}</h3>
      </div>)}
      {error && <h3 className="error">{error}</h3>}
      </div>
  )
}

export default Workspace