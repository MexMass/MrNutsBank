import { useAuth } from "@/components/custom/contexts/AuthContext";

const ProfilePage = () => {
  const { user, logout } = useAuth();

  return (
      <>
    <div>
      <h1>Welcome, {user?.name}</h1>
      <p>{user?.email}</p>
      <button onClick={logout}>Log out</button>
    </div>
      </>
  )

}

export default ProfilePage;