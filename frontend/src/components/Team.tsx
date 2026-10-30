import type { TeamType } from "./TeamType"

const Team = ({team,error}:{team:TeamType,error:string}) => {
  return (
    <div className="space-y-2 text-sm text-slate-700 break-words [&_span]:font-semibold [&_span]:text-slate-500">
    <h3><span>Team Id:</span> {team.id}</h3>
    <h3><span>Team Name:</span> {team.name}</h3>
    <h3><span>Workspace Id:</span> {team.workspaceId}</h3>
    <h3><span>CreatedAt:</span> {team.createdAt}</h3>
    {error!=""&&<h3 className='text-red-500 text-center'>{error}</h3>}

    </div>
  )
}

export default Team