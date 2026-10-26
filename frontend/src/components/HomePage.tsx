import  { useEffect, useState } from 'react'
import Navbar from './Navbar'
import Footer from './Footer'

import { useAuth } from './AuthContext'
import { useNavigate } from 'react-router-dom'
import Workspaces from './Workspaces'
import Workspace from './Workspace'
type WorkspaceType = 
{
  companyEmail: string;
  companyName: string;
  country: string;
  id: string;
  name:string
}
import type { ProfileType } from './ProfileType'

const HomePage = ({profile}:{profile:ProfileType}) => {
return (
    <>
    <Navbar profile={profile}/>
    <section className='workspaces-section'>
    
    <h1>Workspace</h1>
    {profile && profile.workspace != null && profile.verified == true?<Workspace  profile={profile} workspace={profile.workspace}/>:<h2 className='notfound'>No workspace found.</h2>}

    </section>
    <Footer profile={profile}/>
    </>
  )
}

export default HomePage