
import React, { useEffect } from 'react';
import { Outlet } from 'react-router-dom';
import { useAuth } from './contexts/AuthContext';
import { ClipLoader } from 'react-spinners';

const ProtectedRoute: React.FC<{
  children?: React.ReactNode;
}> = ({ children }) => {
  const auth = useAuth();

  useEffect(() =>{
    if(auth.authStatus === 'unauthenticated')
      auth.logout();
  },[auth.authStatus])

  // check the request status
  if (auth.authStatus === 'pending' || auth.authStatus === 'unauthenticated') {
    return <ClipLoader />
  }

  return children ? children : <Outlet />;
};

export default ProtectedRoute;