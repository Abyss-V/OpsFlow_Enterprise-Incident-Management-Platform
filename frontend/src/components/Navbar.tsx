import { useNavigate } from 'react-router-dom';
import '../App.css'
import { useAuth } from './AuthContext';
import type { ProfileType } from './ProfileType'
const Navbar = ({profile}:{profile:ProfileType}) => {
  const { logout } = useAuth();
  const navigate = useNavigate()
  return (
   <nav className='navbar'>
    <div className="navbar-logo-container">
      <a className="navbar-logo"><span>O</span>ps<span>F</span>low</a>     
    </div>
    <div className="navbar-links-container">
        {profile && profile.role == "PLATFORMADMIN"
        ? 
        (
          <>
        <a onClick={()=>navigate("/adminpanel")}>AdminPanel</a>
        <a onClick={()=>navigate("/profile")}>Profile</a>
        </>
        ):
  (
    <>
        <a onClick={()=>navigate("/")}>Home</a>
        <a onClick={()=>navigate("/profile")}>Profile</a>
        {profile && profile.role == "WORKSPACEADMIN" && <a onClick={()=>navigate("/workspaceadminpanel")}>Workspace Panel</a> }
        </>
  )}
        <a onClick={()=>logout()}>Signout</a>
    </div>
   </nav>
  )
}

export default Navbar