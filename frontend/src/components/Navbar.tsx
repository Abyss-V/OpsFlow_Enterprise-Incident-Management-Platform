import { useNavigate } from 'react-router-dom';
import '../App.css'
import { useAuth } from './AuthContext';
import type { ProfileType } from './ProfileType'
const Navbar = ({profile}:{profile:ProfileType}) => {
  const { logout } = useAuth();
  const navigate = useNavigate()
  return (
   <nav className='fixed z-1 top-0 left-0 h-screen w-64 bg-slate-900 text-white p-6 flex flex-col'>
    <div className="mb-10">
      <a className="text-2xl font-bold mb-10"><span>O</span>ps<span>F</span>low</a>     
    </div>
    <div className="flex flex-col flex-1 gap-2">
        {profile && profile.role == "PLATFORMADMIN"
        ? 
        (
          <>
        <a className='block px-4 py-3 rounded-lg cursor-pointer hover:bg-slate-700' onClick={()=>navigate("/adminpanel")}>AdminPanel</a>
        <a  className='block px-4 py-3 rounded-lg cursor-pointer hover:bg-slate-700' onClick={()=>navigate("/profile")}>Profile</a>
        </>
        ):
  (
    <>
        <a className='block px-4 py-3 rounded-lg cursor-pointer hover:bg-slate-700' onClick={()=>navigate("/")}>Home</a>
        <a className='block px-4 py-3 rounded-lg cursor-pointer hover:bg-slate-700' onClick={()=>navigate("/profile")}>Profile</a>
        {profile && profile.role == "WORKSPACEADMIN" && <a className='block px-4 py-3 rounded-lg cursor-pointer hover:bg-slate-700' onClick={()=>navigate("/workspaceadminpanel")}>Workspace Panel</a> }
        </>
  )}
        <a className='block px-4 py-3 rounded-lg cursor-pointer hover:bg-slate-700 mt-auto' onClick={()=>logout()}>Signout</a>
    </div>
   </nav>
  )
}

export default Navbar