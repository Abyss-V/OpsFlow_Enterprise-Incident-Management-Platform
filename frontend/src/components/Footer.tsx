import { useNavigate } from 'react-router-dom'
import '../App.css'
import type { ProfileType } from './ProfileType'

const Footer = ({profile}:{profile:ProfileType}) => {
  const navigate = useNavigate()
  return (
    <footer className="footer">
      <div className="footer-links-container">
        {profile&& profile.role !="PLATFORMADMIN" && <a>Home</a>}
        <a onClick={()=>navigate("/about")}>About</a>
        <a onClick={()=>navigate("/profile")}>Profile</a>
      </div>
      <div className="footer-logo-container">
      <a><span>O</span>ps<span>F</span>low</a>    
      </div>
      <div className="email-copyright-container">
          <a>yassinemouhib684@gmail.com</a>
          <h3>Copyright 2026-2027</h3>
      </div>
    </footer>
  )
}

export default Footer