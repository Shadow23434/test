import { Link } from "react-router-dom";

const AuthLeftPanel = () => (
  <div className="hidden md:flex w-1/2 h-screen relative overflow-hidden items-center justify-center">
    {/* Tech-inspired gradient background - Deep Blue to Cyan to Purple */}
    <div className="absolute inset-0 animate-gradient bg-gradient-to-br from-blue-900 via-cyan-600 to-purple-700 opacity-95 z-0 shadow-2xl" />

    {/* Circuit pattern overlay */}
    <div className="absolute inset-0 opacity-10 z-5" style={{
      backgroundImage: `url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='1'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E")`,
    }} />

    {/* Glowing orbs with tech colors */}
    <div className="pointer-events-none absolute -top-32 -left-32 w-96 h-96 bg-cyan-400 opacity-20 rounded-full blur-3xl animate-pulse-slow z-10" />
    <div className="pointer-events-none absolute bottom-0 right-0 w-80 h-80 bg-purple-400 opacity-15 rounded-full blur-2xl animate-pulse-slow z-10" />
    <div className="pointer-events-none absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-64 h-64 bg-blue-300 opacity-10 rounded-full blur-3xl animate-pulse-slower z-10" />

    {/* Overlay */}
    <div className="absolute inset-0 bg-black/20 z-20" />

    <div className="relative z-30 flex flex-col justify-center items-center w-full h-full px-10 py-8">
      <Link
        to="/"
        className="flex items-center gap-4 mb-8 transition-transform duration-300 hover:scale-105 hover:drop-shadow-xl"
        title="Quay về trang chủ"
      >
        <img
          src="/robotIcon.png"
          alt="Logo"
          className="h-14 w-14 rounded-full shadow-xl border-2 border-cyan-300"
        />
        <span className="text-4xl font-extrabold text-white drop-shadow-lg tracking-wide">
          ProductivityHub
        </span>
      </Link>

      {/* Robot Illustration */}
      <div className="mb-8 relative">
        <div className="absolute inset-0 bg-cyan-400/30 blur-2xl rounded-full animate-pulse-slow" />
        <img
          src="https://i.pinimg.com/originals/88/5c/b9/885cb9c22fe028b25db7ea87b1e301cd.gif"
          alt="AI Robot Assistant"
          className="relative h-64 w-64 object-contain drop-shadow-2xl"
        />
        {/* Floating tech elements */}
        <div className="absolute top-0 right-0 w-8 h-8 bg-cyan-400/40 rounded-lg animate-float-delayed blur-sm" />
        <div className="absolute bottom-10 left-0 w-6 h-6 bg-purple-400/40 rounded-full animate-float-slow blur-sm" />
        <div className="absolute top-20 left-10 w-4 h-4 bg-blue-300/40 rounded-sm animate-float blur-sm" />
      </div>

      <div className="flex flex-col justify-center items-center w-full">
        <h2 className="text-3xl md:text-4xl font-extrabold mb-4 text-center text-white drop-shadow-xl animate-fade-in">
          Chào mừng bạn đến với ProductivityHub!
        </h2>
        <p className="text-lg md:text-xl text-cyan-100 text-center max-w-md animate-fade-in delay-200 leading-relaxed">
          Quản lý công việc, email, phân tích dữ liệu và họp nhóm hiệu quả hơn
          với trợ lý AI thông minh của chúng tôi.
        </p>
      </div>

      <div className="text-xs text-cyan-200/80 opacity-90 mt-8 animate-fade-in delay-500">
        © 2025 ProductivityHub - Powered by AI
      </div>
    </div>

    {/* Custom animations */}
    <style>{`
      @keyframes gradient {
        0%, 100% { background-position: 0% 50%; }
        50% { background-position: 100% 50%; }
      }
      .animate-gradient {
        background-size: 200% 200%;
        animation: gradient 10s ease-in-out infinite;
      }
      @keyframes fade-in {
        from { opacity: 0; transform: translateY(20px); }
        to { opacity: 1; transform: none; }
      }
      .animate-fade-in {
        animation: fade-in 1.2s cubic-bezier(.4,0,.2,1) both;
      }
      @keyframes float {
        0%, 100% { transform: translateY(0px); }
        50% { transform: translateY(-20px); }
      }
      .animate-float {
        animation: float 3s ease-in-out infinite;
      }
      .animate-float-slow {
        animation: float 4s ease-in-out infinite;
      }
      .animate-float-delayed {
        animation: float 3.5s ease-in-out infinite;
        animation-delay: 0.5s;
      }
      @keyframes pulse-slow {
        0%, 100% { opacity: 0.2; }
        50% { opacity: 0.3; }
      }
      .animate-pulse-slow {
        animation: pulse-slow 4s ease-in-out infinite;
      }
      .animate-pulse-slower {
        animation: pulse-slow 6s ease-in-out infinite;
      }
      .delay-200 { animation-delay: 0.2s; }
      .delay-500 { animation-delay: 0.5s; }
    `}</style>
  </div>
);

export default AuthLeftPanel;
