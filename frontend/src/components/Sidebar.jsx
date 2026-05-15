import { NavLink } from 'react-router-dom';
import { HiX, HiHeart } from 'react-icons/hi';

/** Responsive sidebar with navigation links and role-based menu items */
const Sidebar = ({ menuItems, isOpen, onClose, title }) => {
  return (
    <>
      {/* Mobile overlay */}
      {isOpen && (
        <div className="fixed inset-0 bg-black/50 z-40 lg:hidden" onClick={onClose} />
      )}

      {/* Sidebar */}
      <aside className={`
        fixed lg:static inset-y-0 left-0 z-50 w-72 bg-primary-950 text-white
        transform transition-transform duration-300 ease-in-out
        ${isOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'}
        flex flex-col
      `}>
        {/* Logo / Header */}
        <div className="flex items-center justify-between p-6 border-b border-primary-800/50">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 bg-gradient-to-br from-accent-400 to-accent-600 rounded-xl flex items-center justify-center">
              <HiHeart className="w-6 h-6 text-white" />
            </div>
            <div>
              <h1 className="font-bold text-lg leading-tight">MedCare</h1>
              <p className="text-xs text-primary-300">{title}</p>
            </div>
          </div>
          <button onClick={onClose} className="lg:hidden p-1 hover:bg-primary-800 rounded-lg">
            <HiX className="w-5 h-5" />
          </button>
        </div>

        {/* Navigation Links */}
        <nav className="flex-1 overflow-y-auto p-4 space-y-1">
          {menuItems.map((item) => (
            <NavLink
              key={item.path}
              to={item.path}
              onClick={onClose}
              className={({ isActive }) => `
                flex items-center gap-3 px-4 py-3 rounded-xl text-sm font-medium
                transition-all duration-200
                ${isActive
                  ? 'bg-primary-700/60 text-white shadow-lg shadow-primary-900/20'
                  : 'text-primary-200 hover:bg-primary-800/50 hover:text-white'}
              `}
            >
              <item.icon className="w-5 h-5 flex-shrink-0" />
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        {/* Footer */}
        <div className="p-4 border-t border-primary-800/50">
          <p className="text-xs text-primary-400 text-center">© 2024 MedCare HMS</p>
        </div>
      </aside>
    </>
  );
};

export default Sidebar;
