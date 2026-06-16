import { Link } from "react-router-dom";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Search } from "lucide-react";

const Index = () => {
  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-purple-50 to-pink-50">
      {/* Navigation */}
      <header className="border-b bg-white/80 backdrop-blur-sm">
        <div className="container mx-auto px-4">
          <nav className="flex items-center justify-between py-4">
            <div className="flex items-center space-x-8">
              <h1 className="text-2xl font-bold text-primary">
                ProductivityHub
              </h1>
              <div className="hidden md:flex space-x-6">
                <Link
                  to="/dashboard"
                  className="text-sm hover:text-primary transition-colors"
                >
                  Dashboard
                </Link>
                <Link
                  to="/emails"
                  className="text-sm hover:text-primary transition-colors"
                >
                  Emails
                </Link>
                <Link
                  to="/tasks"
                  className="text-sm hover:text-primary transition-colors"
                >
                  Tasks
                </Link>
                <Link
                  to="/data-analysis"
                  className="text-sm hover:text-primary transition-colors"
                >
                  Analytics
                </Link>
                <Link
                  to="/meetings"
                  className="text-sm hover:text-primary transition-colors"
                >
                  Meetings & Reports
                </Link>
              </div>
            </div>
            <div className="flex items-center space-x-4">
              <Link to="/login">
                <Button variant="ghost">Log In</Button>
              </Link>
              <Link to="/signup">
                <Button>Sign Up</Button>
              </Link>
            </div>
          </nav>
        </div>
      </header>

      {/* Hero Section */}
      <main className="container mx-auto px-4 py-16">
        <div className="max-w-4xl mx-auto text-center space-y-8">
          <div className="space-y-4">
            <h1 className="text-5xl md:text-6xl font-bold leading-tight">
              Global Productivity & Analytics Platform
            </h1>
            <p className="text-lg md:text-xl text-muted-foreground max-w-3xl mx-auto">
              ProductivityHub empowers teams with refined analytics and
              actionable insights to manage emails, tasks, meetings, and data
              analysis in one unified platform.
            </p>
          </div>

          {/* Search Bar */}
          <div className="max-w-2xl mx-auto">
            <div className="relative">
              <Input
                type="text"
                placeholder="Search for features, tasks, or analytics..."
                className="h-14 pr-14 text-base border-2 border-primary/20 focus:border-primary"
              />
              <Button
                size="icon"
                className="absolute right-1 top-1 h-12 w-12 rounded-md"
              >
                <Search className="h-5 w-5" />
              </Button>
            </div>
          </div>

          {/* Partners Section */}
          <div className="pt-12 space-y-6">
            <p className="text-sm text-muted-foreground font-medium">
              Trusted by 3000+ Teams Worldwide
            </p>
            <div className="flex flex-wrap items-center justify-center gap-8 md:gap-12 opacity-60">
              <div className="text-2xl font-bold text-muted-foreground">
                Tencent
              </div>
              <div className="text-2xl font-bold text-muted-foreground">
                FunPlus
              </div>
              <div className="text-2xl font-bold text-muted-foreground">
                UDGames
              </div>
              <div className="text-2xl font-bold text-muted-foreground">
                SoftGames
              </div>
              <div className="text-2xl font-bold text-muted-foreground">
                IGS
              </div>
              <div className="text-2xl font-bold text-muted-foreground">
                NetEase
              </div>
            </div>
          </div>

          {/* Features Preview */}
          <div className="pt-16 grid md:grid-cols-3 gap-8">
            <div className="space-y-3 p-6 rounded-lg bg-white/50 backdrop-blur-sm border">
              <h3 className="text-xl font-semibold">Email Management</h3>
              <p className="text-sm text-muted-foreground">
                Analyze and manage emails efficiently with smart categorization
              </p>
            </div>
            <div className="space-y-3 p-6 rounded-lg bg-white/50 backdrop-blur-sm border">
              <h3 className="text-xl font-semibold">Task Tracking</h3>
              <p className="text-sm text-muted-foreground">
                Assign, track, and notify team members about important tasks
              </p>
            </div>
            <div className="space-y-3 p-6 rounded-lg bg-white/50 backdrop-blur-sm border">
              <h3 className="text-xl font-semibold">Data Analytics</h3>
              <p className="text-sm text-muted-foreground">
                Upload data and visualize insights with interactive charts
              </p>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
};

export default Index;
