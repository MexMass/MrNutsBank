
import React, { useEffect } from 'react';
import { Outlet } from 'react-router-dom';
import { useAuth } from './contexts/AuthContext';
import { ClipLoader } from 'react-spinners';

const ProtectedRoute: React.FC<{
  children?: React.ReactNode;
}> = ({ children }) => {
  const auth = useAuth();

  useEffect(() =>{
    if(auth.requestStatus === 'error')
      auth.logout();
  },[auth.requestStatus])

  // check the request status
  if (auth.requestStatus === 'pending' || auth.requestStatus === 'error') {
    return <ClipLoader />
  }

  return children ? children : <Outlet />;
};

export default ProtectedRoute;