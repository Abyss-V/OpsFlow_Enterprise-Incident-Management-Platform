import Workspace from "./Workspace";

type WorkspaceType = 
{
  companyEmail: string;
  companyName: string;
  country: string;
  id: string;
  name:string;
}
import type { ProfileType } from './ProfileType'
const Workspaces = ({profile,workspaces}:{profile:ProfileType,workspaces:Array<WorkspaceType>}) => {
  return (
    <section className="ml-64 min-h-screen bg-slate-50 p-8">
        {workspaces.length != 0?
        workspaces.map(
          (workspace:WorkspaceType)=>
            {
         
              return(
              <Workspace  profile={profile} workspace={workspace.id}/>
              )
            }

        )
        :<h2 className="text-center text-sm text-slate-500 py-6">No workspace found.</h2>}
    </section>
  )
}

export default Workspaces