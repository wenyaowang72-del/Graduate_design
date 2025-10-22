import { useSelector, useDispatch } from "react-redux";
import { closeHistoryModal } from "../store/historyModalSlice";
import { IconButton } from "@mui/material";
import CloseIcon from "@mui/icons-material/Close";
import DownloadIcon from "@mui/icons-material/Download";
import { useState, useEffect, useRef } from "react";
import useHttpClient from "../hooks/useHttpClient";

// const data = {
//   roundHistory: [
//     {
//       roundNumber: 1,
//       turnHistory: [
//         {
//           roleName: "Hofstad Network",
//           action: {
//             actionDescription: "testtesttesttest",
//             diceList: [6, 4],
//             scored: true,
//             totalScore: 11,
//             arguments: [
//               {
//                 round: 1,
//                 role: "Hofstad Network",
//                 description: "yesyesyseesare",
//                 senderRole: "Hofstad Network",
//                 senderUser: "LL",
//                 valid: true,
//                 support: true,
//               },
//               {
//                 round: 1,
//                 role: "Hofstad Network",
//                 description: "faefwfsafew",
//                 senderRole: "The Dutch Coalition Government",
//                 senderUser: "AA",
//                 valid: false,
//                 support: false,
//               },
//               {
//                 round: 1,
//                 role: "Hofstad Network",
//                 description: "safewfscdscw",
//                 senderRole: "Hofstad Network",
//                 senderUser: "LL",
//                 valid: false,
//                 support: true,
//               },
//             ],
//             success: true,
//           },
//         },
//         {
//           roleName: "Dutch Government",
//           action: {
//             actionDescription: "hewfjslafew",
//             diceList: [5, 5],
//             scored: true,
//             totalScore: 10,
//             arguments: [
//               {
//                 round: 1,
//                 role: "Dutch Government",
//                 description: "ewqfxwexxa",
//                 senderRole: "The Dutch Coalition Government",
//                 senderUser: "AA",
//                 valid: false,
//                 support: true,
//               },
//             ],
//             success: true,
//           },
//         },
//       ],
//     },
//     {
//       roundNumber: 2,
//       turnHistory: [
//         {
//           roleName: "Hofstad Network",
//           action: {
//             actionDescription: "testtesttesttest",
//             diceList: [6, 4],
//             scored: true,
//             totalScore: 11,
//             arguments: [
//               {
//                 round: 1,
//                 role: "Hofstad Network",
//                 description: "yesyesyseesare",
//                 senderRole: "Hofstad Network",
//                 senderUser: "LL",
//                 valid: true,
//                 support: true,
//               },
//               {
//                 round: 1,
//                 role: "Hofstad Network",
//                 description: "faefwfsafew",
//                 senderRole: "The Dutch Coalition Government",
//                 senderUser: "AA",
//                 valid: false,
//                 support: false,
//               },
//               {
//                 round: 1,
//                 role: "Hofstad Network",
//                 description: "safewfscdscw",
//                 senderRole: "Hofstad Network",
//                 senderUser: "LL",
//                 valid: false,
//                 support: true,
//               },
//             ],
//             success: true,
//           },
//         },
//         {
//           roleName: "Dutch Government",
//           action: {
//             actionDescription: "hewfjslafew",
//             diceList: [5, 5],
//             scored: true,
//             totalScore: 10,
//             arguments: [
//               {
//                 round: 1,
//                 role: "Dutch Government",
//                 description: "ewqfxwexxa",
//                 senderRole: "The Dutch Coalition Government",
//                 senderUser: "AA",
//                 valid: false,
//                 support: true,
//               },
//             ],
//             success: true,
//           },
//         },
//       ],
//     },
//   ],
// };

const HistoryModal = () => {
  const isOpen = useSelector((state) => state.historyModal.isOpen);
  const dispatch = useDispatch();
  const contentRef = useRef(null);
  const roomId = useSelector((state) => state.userState.roomId);
  const { fetchGameHistory } = useHttpClient();
  const [historyData, setHistoryData] = useState(null);

  // Fetch game history when the modal opens
  useEffect(() => {
    if (isOpen && roomId) {
      fetchGameHistory(roomId)
        .then((data) => {
          setHistoryData(data);
        })
        .catch((err) => {
          console.error("Failed to fetch game history:", err);
        });
    }
  }, [isOpen, roomId, fetchGameHistory]);


  const handlePrint = () => {
    const printContent = contentRef.current;
    const printWindow = window.open("", "_blank", "width=800,height=600");

    const roomId = historyData?.roomId || "UnknownRoom";

    if (printWindow && printContent) {
      const style = `
      <style>
        body {
          font-family: sans-serif;
          padding: 20px;
          color: black;
          background-color: white;
        }
        h1 {
          font-size: 24px;
          font-weight: bold;
          margin-bottom: 20px;
          color: black;
        }
        h2 {
          font-size: 20px;
          margin-top: 16px;
          color: black;
        }
        .text-white { color: black !important; }
        .text-primary, .text-secondary { color: black !important; }
        .rounded-xl, .shadow-md {
          border: 1px solid #ccc;
          padding: 10px;
          margin: 10px 0;
          border-radius: 8px;
        }
      </style>
    `;

      const titleHTML = `<h1>Game History - Room ID: ${roomId}</h1>`;

      printWindow.document.write(`
      <html>
        <head>
          <title>GameHistory-${roomId}</title>
          ${style}
        </head>
        <body>
          ${titleHTML}
          ${printContent.innerHTML}
        </body>
      </html>
    `);

      printWindow.document.close();
      printWindow.focus();
      setTimeout(() => {
        printWindow.print();
        printWindow.close();
      }, 300);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-60 flex items-center justify-center backdrop-blur-sm">
      <div className="flex max-h-[90vh] w-[80vw] flex-col overflow-hidden rounded-2xl border-1 border-border bg-background shadow-xl">
        {/* Header*/}
        <div className="mb-4 flex items-center justify-between bg-foreground p-4">
          <h2 className="px-4 text-2xl font-bold">History</h2>
          <div>
            <IconButton
              onClick={() => handlePrint(historyData)}
              className="rounded-full px-2 py-2 text-primary"
            >
              <DownloadIcon />
            </IconButton>
            <IconButton
              onClick={() => dispatch(closeHistoryModal())}
              className="rounded-full px-2 py-2 text-primary"
            >
              <CloseIcon />
            </IconButton>
          </div>
        </div>

        {/* Scrollable Content */}
        <div
          ref={contentRef}
          className="min-h-[60vh] flex-1 overflow-y-auto rounded-md px-4"
        >
          {historyData ? (
            historyData.roundHistory.map((round, roundIdx) => (
              <div
                key={roundIdx}
                className="border-b-2 border-dashed border-border p-4 shadow-md"
              >
                <h2 className="text-3xl font-bold text-primary">
                  Round {round.roundNumber}
                </h2>
                {round.turnHistory.map((turn, turnIdx) => (
                  <div key={turnIdx} className="rounded-xl p-4">
                    <h3 className="text-lg font-semibold text-secondary">
                      {turn.roleName}
                    </h3>
                    <p className="text-sm text-white">
                      <strong>Action:</strong> {turn.action.actionDescription}
                    </p>
                    <p className="text-sm">
                      <strong>Dice:</strong> {turn.action.diceList.join(", ")} |{" "}
                      <strong>Score:</strong> {turn.action.totalScore}
                    </p>
                    <p className="text-sm">
                      {/* <strong>Scored:</strong> {turn.action.scored ? "✅" : "❌"}{" "} */}
                      <strong>Success:</strong>{" "}
                      {turn.action.success ? "✅" : "❌"}{" "}
                    </p>
                    <div className="mt-2 space-y-1">
                      <p className="text-sm font-semibold">Arguments:</p>
                      {turn.action.arguments.map((arg, argIdx) => (
                        <div key={argIdx} className="ml-4 rounded text-sm">
                          <p>
                            <strong>From:</strong> {arg.senderUser} (
                            {arg.senderRole})
                          </p>
                          <p>
                            <strong>Description:</strong> {arg.description}
                          </p>
                          <p>
                            <strong>Valid:</strong> {arg.valid ? "✅" : "❌"} |{" "}
                            <strong>Support:</strong>{" "}
                            {arg.support ? "👍" : "👎"}
                          </p>
                        </div>
                      ))}
                    </div>
                  </div>
                ))}
              </div>
            ))
          ) : (
            <div className="px-4 py-8">
              No history data... Check if room exist or roomId is not null.
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default HistoryModal;
