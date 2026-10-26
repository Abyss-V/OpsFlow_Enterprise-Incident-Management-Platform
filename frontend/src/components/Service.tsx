import React from 'react'

const Service = ({service,error}:{service: any,error:any}) => {
  return (
   <div className='service-container'>
   <h3><span>Service Id:</span> {service.id}</h3>
   <h3><span>Service Name:</span> {service.name}</h3>
   <h3><span>Service Workspace Id:</span> {service.workspace}</h3>
   <h3><span>Responsible Team Id:</span> {service.responsibleTeam}</h3>
   <h3><span>CreatedAt:</span> {service.createdAt}</h3>
   {error&&<h3 className='error'>{error}</h3>}

   </div>
  )
}

export default Service