import  { useEffect, useState } from 'react'
import Navbar from './Navbar'
import Footer from './Footer'

import { useAuth } from './AuthContext'
import { useNavigate } from 'react-router-dom'
import Workspaces from './Workspaces'
import Workspace from './Workspace'

import type { ProfileType } from './ProfileType'

const HomePage = ({profile}:{profile:ProfileType}) => {
return (
    <>
    <Navbar profile={profile}/>
    <section className="ml-64 min-h-screen bg-slate-50 p-8 space-y-6">
    
    <h1 className='text-2xl font-bold text-slate-900'>Workspace</h1>
    <div className="bg-white rounded-xl border border-slate-200 shadow-sm p-6">
  {profile && profile.workspace != null && profile.verified == true
    ? <Workspace profile={profile} workspace={profile.workspace}/>
    : <h2 className="text-center text-sm text-slate-500 py-6">No workspace found.</h2>}
</div>

    </section>
    
    </>
  )
}

export default HomePage