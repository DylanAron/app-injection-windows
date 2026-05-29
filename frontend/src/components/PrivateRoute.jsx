import { Navigate, useLocation } from 'react-router-dom';

function PrivateRoute({ children, requireAdmin = false }) {
  const location = useLocation();
  let userItem = localStorage.getItem('user');
  
  if (!userItem) {
    // 未登录，跳转到登录页，并记录当前路径
    return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  }

  const user = JSON.parse(userItem);
  if (requireAdmin && user.role !== 'ADMIN') {
    return <Navigate to="/403" replace />;
  }

  return children;
}

export default PrivateRoute;
