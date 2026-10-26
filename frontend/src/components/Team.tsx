
const Team = ({team,error}:{team:any,error:any}) => {
  return (
    <div className="team-container">
    <h3><span>Team Id:</span> {team.id}</h3>
    <h3><span>Team Name:</span> {team.name}</h3>
    <h3><span>Workspace Id:</span> {team.workspaceId}</h3>
    <h3><span>CreatedAt:</span> {team.createdAt}</h3>
    {error!=""&&<h3 className='error'>{error}</h3>}

    </div>
  )
}

export default Team