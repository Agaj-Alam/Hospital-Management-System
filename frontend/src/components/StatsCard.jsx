/** Reusable stats card for dashboard metrics */
const StatsCard = ({ title, value, icon: Icon, color = 'primary', trend }) => {
  const colorMap = {
    primary: 'from-primary-500 to-primary-700 shadow-primary-500/25',
    accent: 'from-accent-500 to-accent-700 shadow-accent-500/25',
    red: 'from-red-500 to-red-700 shadow-red-500/25',
    amber: 'from-amber-500 to-amber-700 shadow-amber-500/25',
    emerald: 'from-emerald-500 to-emerald-700 shadow-emerald-500/25',
    blue: 'from-blue-500 to-blue-700 shadow-blue-500/25',
  };

  return (
    <div className="card group hover:scale-[1.02] transition-transform duration-300">
      <div className="flex items-center justify-between">
        <div>
          <p className="text-sm text-gray-500 font-medium">{title}</p>
          <p className="text-3xl font-bold text-gray-800 mt-1">{value}</p>
          {trend && <p className="text-xs text-emerald-600 mt-1">{trend}</p>}
        </div>
        <div className={`w-14 h-14 bg-gradient-to-br ${colorMap[color]} rounded-2xl flex items-center justify-center shadow-lg`}>
          <Icon className="w-7 h-7 text-white" />
        </div>
      </div>
    </div>
  );
};

export default StatsCard;
