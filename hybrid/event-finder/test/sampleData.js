/** A cut-down copy of what the admin app uploads to Firebase. */
export const firebaseJson = JSON.stringify({
  e1: {
    id: 1, name: 'Greenwich Tech Fair', date: '15/03/2027', location: 'Hanoi Campus',
    organiser: 'Student Union', type: 'Conference', status: 'Upcoming',
    description: 'Annual technology fair', email: 'fair@example.com', phone: '0123456789',
    sessions: {
      s2: { id: 2, name: 'AI Panel', time: '10:30', speaker: 'Prof Tran', room: 'A2', type: 'Panel Discussion', description: '' },
      s1: { id: 1, name: 'Opening Keynote', time: '09:00', speaker: 'Dr Lee', room: 'A1', type: 'Keynote', description: '' },
    },
  },
  e4: {
    id: 4, name: 'Mobile Dev Meetup', date: '24/11/2026', location: 'Stockwell Street',
    organiser: 'Mobile Dev Club', type: 'Meetup', status: 'Upcoming',
    description: '', email: 'club@gre.ac.uk', phone: '',
  },
  e2: {
    id: 2, name: 'Android Workshop', date: '02/03/2027', location: 'Room 101',
    organiser: 'CS Society', type: 'Workshop', status: 'Upcoming',
    description: '', email: 'cs@example.com', phone: '',
  },
});
