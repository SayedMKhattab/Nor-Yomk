import React from 'react';

export const CrescentLogo: React.FC<{ className?: string }> = ({ className = 'w-16 h-16' }) => (
  <svg viewBox="0 0 108 108" fill="none" className={className} aria-hidden="true">
    <rect width="108" height="108" rx="24" fill="#0B3D2E" />
    <path d="M54 14L94 54L54 94L14 54Z" stroke="#C9A23F" strokeOpacity="0.45" strokeWidth="1.5" fill="#135E46" />
    <rect
      x="26"
      y="26"
      width="56"
      height="56"
      rx="4"
      stroke="#C9A23F"
      strokeOpacity="0.35"
      strokeWidth="1.2"
    />
    <path
      d="M62 31C48.745 31 38 41.745 38 55C38 68.255 48.745 79 62 79C52.5 76.2 46 66.5 46 55C46 43.5 52.5 33.8 62 31Z"
      fill="#C9A23F"
    />
    <path
      d="M69 44L71.2 49.5L77 49.5L72.3 53L74.1 58.5L69 55L63.9 58.5L65.7 53L61 49.5L66.8 49.5Z"
      fill="#FBF8F1"
    />
  </svg>
);

export const GeometricLattice: React.FC<{ className?: string }> = ({ className = '' }) => (
  <svg
    viewBox="0 0 320 320"
    fill="none"
    className={className}
    aria-hidden="true"
  >
    <circle cx="160" cy="160" r="142" stroke="currentColor" strokeWidth="1" strokeOpacity="0.18" />
    <circle cx="160" cy="160" r="108" stroke="currentColor" strokeWidth="1" strokeOpacity="0.14" />
    <path d="M160 18L302 160L160 302L18 160Z" stroke="currentColor" strokeWidth="1" strokeOpacity="0.16" />
    <rect x="60" y="60" width="200" height="200" stroke="currentColor" strokeWidth="1" strokeOpacity="0.16" />
  </svg>
);
