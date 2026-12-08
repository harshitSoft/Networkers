import { Navigate, Route, Routes } from "react-router-dom";
import ProtectedRoute from "../components/ProtectedRoute.jsx";
import AdminRoute from "../components/AdminRoute.jsx";
import AppLayout from "../layouts/AppLayout.jsx";
import LandingPage from "../pages/public/LandingPage.jsx";
import AboutPage from "../pages/public/AboutPage.jsx";
import PublicChapters from "../pages/public/PublicChapters.jsx";
import PublicEvents from "../pages/public/PublicEvents.jsx";
import GalleryPage from "../pages/public/GalleryPage.jsx";
import Login from "../pages/auth/Login.jsx";
import JoinRequestPage from "../pages/public/JoinRequestPage.jsx";
import PrivacyPolicyPage from "../pages/public/PrivacyPolicyPage.jsx";
import Profile from "../pages/auth/Profile.jsx";
import Dashboard from "../pages/dashboard/Dashboard.jsx";
import PublicDashboard from "../pages/dashboard/PublicDashboard.jsx";
import BusinessProfile from "../pages/business/BusinessProfile.jsx";
import BusinessDirectory from "../pages/business/BusinessDirectory.jsx";
import BusinessDetails from "../pages/business/BusinessDetails.jsx";
import MyNetwork from "../pages/connections/MyNetwork.jsx";
import ConnectionsDashboard from "../pages/connections/ConnectionsDashboard.jsx";
import MemberDirectory from "../pages/connections/MemberDirectory.jsx";
import MemberProfile from "../pages/connections/MemberProfile.jsx";
import ReferralsReceived from "../pages/referrals/ReferralsReceived.jsx";
import ReferralsGiven from "../pages/referrals/ReferralsGiven.jsx";
import GiveReferral from "../pages/referrals/GiveReferral.jsx";
import UserChapters from "../pages/chapters/UserChapters.jsx";
import UserEvents from "../pages/events/UserEvents.jsx";
import VisitorRegistration from "../pages/events/VisitorRegistration.jsx";
import BusinessOpportunities from "../pages/opportunities/BusinessOpportunities.jsx";
import CreateOpportunity from "../pages/opportunities/CreateOpportunity.jsx";
import Meetups from "../pages/meetups/Meetups.jsx";
import MeetupDetails from "../pages/meetups/MeetupDetails.jsx";
import MyMeetings from "../pages/meetings/MyMeetings.jsx";
import CommunityFeed from "../pages/community/CommunityFeed.jsx";
import Notifications from "../pages/notifications/Notifications.jsx";
import AdminDashboard from "../pages/admin/AdminDashboard.jsx";
import ManageUsers from "../pages/admin/ManageUsers.jsx";
import CreateUser from "../pages/admin/CreateUser.jsx";
import ManageChapters from "../pages/admin/ManageChapters.jsx";
import ManageEvents from "../pages/admin/ManageEvents.jsx";
import AdminReferrals from "../pages/admin/AdminReferrals.jsx";
import ManageBusinesses from "../pages/admin/ManageBusinesses.jsx";
import ManageMeetups from "../pages/admin/ManageMeetups.jsx";
import EditMeetup from "../pages/admin/EditMeetup.jsx";
import ReferralAnalytics from "../pages/admin/ReferralAnalytics.jsx";
import ManageMonthlyMeetings from "../pages/admin/ManageMonthlyMeetings.jsx";
import ManageVisitors from "../pages/admin/ManageVisitors.jsx";
import VisitorDetails from "../pages/admin/VisitorDetails.jsx";
import ManageGallery from "../pages/admin/ManageGallery.jsx";
import UserControl from "../pages/admin/UserControl.jsx";
import EventFees from "../pages/admin/EventFees.jsx";
import { useAuth } from "../context/AuthContext.jsx";
import Tips from "../pages/tips/Tips.jsx";
import Tyfcb from "../pages/tyfcb/Tyfcb.jsx";
import ManageTips from "../pages/admin/ManageTips.jsx";
import GroupsPage from "../pages/groups/GroupsPage.jsx";
import CreateGroupPage from "../pages/groups/CreateGroupPage.jsx";
import GroupDetailPage from "../pages/groups/GroupDetailPage.jsx";
import GroupMembersPage from "../pages/groups/GroupMembersPage.jsx";
import InviteMembersPage from "../pages/groups/InviteMembersPage.jsx";
import GroupInvitationsPage from "../pages/groups/GroupInvitationsPage.jsx";
import CreateTopicPage from "../pages/groups/CreateTopicPage.jsx";
import TopicDiscussionPage from "../pages/groups/TopicDiscussionPage.jsx";
import Testimonials from "../pages/testimonials/Testimonials.jsx";
import ManageTestimonials from "../pages/admin/ManageTestimonials.jsx";
import ManageConnections from "../pages/admin/ManageConnections.jsx";

export default function AppRoutes() {
  const { user, isAdmin } = useAuth();
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      <Route path="/about" element={<AboutPage />} />
      <Route path="/chapters" element={<PublicChapters />} />
      <Route path="/chapter" element={<PublicChapters />} />
      <Route path="/events" element={<PublicEvents />} />
      <Route path="/gallery" element={<GalleryPage />} />
      <Route path="/login" element={<Login />} />
      <Route path="/join" element={<JoinRequestPage />} />
      <Route path="/privacy-policy" element={<PrivacyPolicyPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route path="/dashboard" element={isAdmin ? <Navigate to="/admin" replace /> : <Dashboard />} />
          <Route path="/public-dashboard" element={<PublicDashboard />} />
          <Route path="/business/profile" element={<BusinessProfile />} />
          <Route path="/business/directory" element={<BusinessDirectory />} />
          <Route path="/business/profiles" element={<BusinessDirectory />} />
          <Route path="/businesses" element={<BusinessDirectory />} />
          <Route path="/business/:id" element={<BusinessDetails />} />
          <Route path="/businesses/:id" element={<BusinessDetails />} />
          <Route path="/connections" element={<MyNetwork />} />
          <Route path="/connections/dashboard" element={<ConnectionsDashboard />} />
          <Route path="/connections/discover" element={<MemberDirectory />} />
          <Route path="/connections/members/:id" element={<MemberProfile />} />
          <Route path="/network" element={<MyNetwork />} />
          <Route path="/referrals/received" element={<ReferralsReceived />} />
          <Route path="/referrals/given" element={<ReferralsGiven />} />
          <Route path="/give-referral" element={<GiveReferral />} />
          <Route path="/referrals/create" element={<GiveReferral />} />
          <Route path="/tyfcb" element={<Tyfcb />} />
          <Route path="/tyfcb/give" element={<Tyfcb />} />
          <Route path="/tyfcb/history" element={<Tyfcb />} />
          <Route path="/testimonials" element={<Testimonials />} />
          <Route path="/testimonials/history" element={<Testimonials />} />
          <Route path="/user/chapters" element={<UserChapters />} />
          <Route path="/user/events" element={<UserEvents />} />
          <Route path="/user/visitors" element={<VisitorRegistration />} />
          <Route path="/opportunities" element={<BusinessOpportunities />} />
          <Route path="/opportunities/create" element={<CreateOpportunity />} />
          <Route path="/meetups" element={<Meetups />} />
          <Route path="/meetups/:id" element={<MeetupDetails />} />
          <Route path="/meetings" element={<MyMeetings />} />
          <Route path="/community" element={<CommunityFeed />} />
          <Route path="/groups" element={<GroupsPage />} />
          <Route path="/groups/create" element={<CreateGroupPage />} />
          <Route path="/groups/invitations" element={<GroupInvitationsPage />} />
          <Route path="/groups/:id" element={<GroupDetailPage />} />
          <Route path="/groups/:id/members" element={<GroupMembersPage />} />
          <Route path="/groups/:id/invite" element={<InviteMembersPage />} />
          <Route path="/groups/:id/topics/new" element={<CreateTopicPage />} />
          <Route path="/groups/:id/topics/:topicId" element={<TopicDiscussionPage />} />
          <Route path="/notifications" element={<Notifications />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="/tips" element={<Tips />} />
          <Route path="/tips/:id" element={<Tips />} />
        </Route>
      </Route>
      <Route element={<AdminRoute />}>
        <Route element={<AppLayout />}>
          <Route path="/admin" element={isAdmin ? <AdminDashboard /> : <Navigate to="/dashboard" replace />} />
          <Route path="/admin/users" element={<ManageUsers />} />
          <Route path="/admin/users/create" element={<CreateUser />} />
          <Route path="/admin/members/create" element={<CreateUser />} />
          <Route path="/admin/gallery" element={<ManageGallery />} />
          <Route path="/admin/user-control" element={<UserControl />} />
          <Route path="/admin/chapters" element={<ManageChapters />} />
          <Route path="/admin/events" element={<ManageEvents />} />
          <Route path="/admin/event-fees" element={<EventFees />} />
          <Route path="/admin/businesses" element={<ManageBusinesses />} />
          <Route path="/admin/meetups" element={<ManageMeetups />} />
          <Route path="/admin/meetups/:id" element={<EditMeetup />} />
          <Route path="/admin/referrals" element={<AdminReferrals />} />
          <Route path="/admin/revenue-analytics" element={<ReferralAnalytics />} />
          <Route path="/admin/analytics" element={<ReferralAnalytics />} />
          <Route path="/admin/monthly-meetings" element={<ManageMonthlyMeetings />} />
          <Route path="/admin/visitors" element={<ManageVisitors />} />
          <Route path="/admin/visitors/details" element={<VisitorDetails />} />
          <Route path="/admin/tips" element={user?.role === "SUPER_ADMIN" ? <ManageTips /> : <Navigate to="/admin" replace />} />
          <Route path="/admin/testimonials" element={<ManageTestimonials />} />
          <Route path="/admin/connections" element={<ManageConnections />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
