import { Button } from "@/components/ui/button";
import { toast } from "sonner";

const HomePage = () => {

  return (
    <>
      This is the homepage


      <Button variant="ghost" className="w-full" asChild>
        <a href={"/login"}>
          Go to login
        </a>
      </Button>


      <Button variant="outline" onClick={() => toast("Event has been created")}>
        Default
      </Button>
      <Button
        variant="outline"
        onClick={() => toast.success("Event has been created", {position: "top-center"})}
      >
        Success
      </Button>
    </>
  )

}

export default HomePage;