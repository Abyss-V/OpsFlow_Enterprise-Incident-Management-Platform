import type { ServiceType } from "./ServiceType"


const Service = ({service,error}:{service:ServiceType,error:string}) => {
  return (
   <div className="space-y-2 text-sm text-slate-700 break-words [&_span]:font-semibold [&_span]:text-slate-500">
   <h3><span>Service Id:</span> {service.id}</h3>
   <h3><span>Service Name:</span> {service.name}</h3>
   <h3><span>Service Workspace Id:</span> {service.workspace}</h3>
   <h3><span>Responsible Team Id:</span> {service.responsibleTeam}</h3>
   <h3><span>CreatedAt:</span> {service.createdAt}</h3>
   {error&&<h3 className='text-red-500 text-center'>{error}</h3>}

   </div>
  )
}

export default Service