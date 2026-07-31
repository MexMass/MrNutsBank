import { Button } from "@/components/ui/button";

const HomePage = () => {

  return (
      <>
        This is the homepage

        
        <Button variant="ghost" className="w-full" asChild>
          <a href={"/login"}>
            Go to login
          </a>
        </Button>
      </>
  )

}

export default HomePage;