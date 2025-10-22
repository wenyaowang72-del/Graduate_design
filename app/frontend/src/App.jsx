import React, { useRef } from "react";
import { BrowserRouter, Routes, Route } from "react-router-dom";

import GamePage from "./pages/GamePage";
import SettingPage from "./pages/SettingPage";
import EnterRoomPage from "./pages/EnterRoomPage";
import ChooseRolePage from "./pages/ChooseRolePage";
import SetObjectivesPage from "./pages/SetObjectivesPage";
import VotingPage from "./pages/VotingPage";
import ResultPage from "./pages/ResultPage";

import SecondVotingPage from "./pages/SecondVotingPage";
import AgreementResultPage from "./pages/AgreementResultPage";
import FacilitatorPage from "./pages/FacilitatorPage";
import { WebSocketProvider } from "./context/WebSocketContext";
import { StompManagerProvider } from "./context/StompManagerContext";
import Layout from "./components/Layout";
import NavController from "./components/NavController";
import AuthPage from "./pages/AuthPage";
import ScoreBoardPage from "./pages/ScoreBoardPage";
import ElectionResultPage from "./pages/ElectionResultPage";
import ReconnectManager from "./components/ReconnectManager";
import TestAgreementStatusPage from "./pages/TestAgreementStatusPage";
import OutComePage from "./pages/OutComePage";
import HistoryModal from "./components/HistoryModal";
import ForceModal from "./components/ForceModal";

function App() {
  return (
    <WebSocketProvider>
      <StompManagerProvider>
        <BrowserRouter>
          <NavController />
          <ReconnectManager />
          <HistoryModal />
          <ForceModal />
          <Routes>
            <Route element={<Layout />}>
              <Route path="/" element={<AuthPage />} />
              <Route path="/game" element={<GamePage />} />
              <Route path="/setting" element={<SettingPage />} />{" "}
              <Route path="/enter-room" element={<EnterRoomPage />} />
              <Route path="/choose-role" element={<ChooseRolePage />} />
              <Route path="/set-objectives" element={<SetObjectivesPage />} />
              <Route path="/voting" element={<VotingPage />} />
              <Route path="/result" element={<ResultPage />} />
              <Route path="/second-voting" element={<SecondVotingPage />} />
              <Route
                path="/test-agreement"
                element={<TestAgreementStatusPage />}
              />
              <Route path="/agree-result" element={<AgreementResultPage />} />
              <Route path="/facilitator" element={<FacilitatorPage />} />
              <Route path="/score" element={<ScoreBoardPage />} />
              <Route path="/election-result" element={<ElectionResultPage />} />
              <Route path="/out-come" element={<OutComePage />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </StompManagerProvider>
    </WebSocketProvider>
  );
}

export default App;
