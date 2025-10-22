import { useState, useEffect, useRef } from "react";
import { createPortal } from "react-dom";
import { twMerge } from "tailwind-merge";
import { IconButton } from "@mui/material";
import CloseIcon from "@mui/icons-material/Close";
import DownloadIcon from "@mui/icons-material/Download";
import gameInfoFile from "../assets/terror-in-tilbergv2.pdf";
import gameMap from "../assets/terror-in-tilberg-map.png";
import AutoStoriesRoundedIcon from "@mui/icons-material/AutoStoriesRounded";

const GameInfo = () => {
  const [isModalOpen, setIsModalOpen] = useState(false);

  const handleToggleModel = () => {
    setIsModalOpen(!isModalOpen);
  };

  return (
    <div>
      <GameInfoModal
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
      />
      <IconButton
        onClick={handleToggleModel}
        className="rounded-full px-2 py-2 text-primary"
      >
        <AutoStoriesRoundedIcon />
      </IconButton>
    </div>
  );
};

export default GameInfo;

const GameInfoModal = ({ isModalOpen, setIsModalOpen }) => {
  const overlayRef = useRef(null);

  const h1Class = "text-3xl font-bold text-primary mb-1 text-center";
  const h2Class = "text-2xl font-bold text-copy-light mb-2 text";
  const pClass = "text-copy-light mb-4";

  const olClass = "list-decimal pl-6 text-copy-light mb-4 flex flex-col gap-2";

  // Tailwind classes for the table
  const tableBase =
    "table-auto border border-border border-collapse text-copy-light text-sm mb-4 w-2/3 m-auto";

  const headerClass = "";
  const thClass = "border border-border px-4 py-2 text-left font-bold";
  const tdClass = "border border-border px-4 py-2 text-left";

  useEffect(() => {
    if (isModalOpen) {
      if (overlayRef.current) {
        overlayRef.current.focus();
      }
    }
  }, [isModalOpen]);

  const handleOverlayClick = (e) => {
    if (e.target === e.currentTarget) {
      setIsModalOpen(false);
    }
  };

  const handleDownload = () => {
    const link = document.createElement("a");
    link.href = gameInfoFile;
    link.download = "terror-in-tilbergv2.pdf";
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  return createPortal(
    <div
      tabIndex="-1"
      ref={overlayRef}
      onClick={handleOverlayClick}
      onKeyDown={(e) => {
        if (e.key === "Escape") {
          setIsModalOpen(false);
        }
      }}
      className={twMerge(
        "absolute top-0 right-0 z-50 flex h-full w-full items-center justify-center bg-black/50 backdrop-blur-sm transition-all duration-300 ease-in-out",
        isModalOpen
          ? "pointer-events-auto opacity-100"
          : "pointer-events-none opacity-0",
      )}
    >
      <div
        className={twMerge(
          "flex aspect-[4/3] h-4/5 flex-col overflow-hidden rounded-4xl bg-background",
        )}
      >
        {/* Header*/}
        <div className="flex items-center justify-between bg-foreground px-8 py-4">
          <h2 className="px-8 text-2xl font-bold text-copy-light">Game Info</h2>

          <div>
            <IconButton
              className="rounded-full px-2 py-2 text-primary"
              onClick={handleDownload}
            >
              <DownloadIcon />
            </IconButton>
            <IconButton
              onClick={() => setIsModalOpen(false)}
              className="rounded-full px-2 py-2 text-primary"
            >
              <CloseIcon />
            </IconButton>
          </div>
        </div>
        {/* Content */}
        <div className="overflow-y-auto px-16 py-8">
          <h1 className={h1Class}>Terror in Tilberg</h1>
          <p className="mb-4 text-center text-copy-light">
            a Matrix Game by Tim Price
          </p>
          <h2 className={h2Class}>Introduction</h2>
          <p className={pClass}>
            This is a Matrix Game about a possible terrorist campaign in the run
            up to the Dutch Elections in 2017. It was designed and run in the
            space of a single morning.
          </p>
          <img className="m-auto my-4 w-2/3" src={gameMap} />

          <h2 className={h2Class}>The Netherlands</h2>
          <p className={pClass}>
            The Netherlands is the main constituent country of the Kingdom of
            the Netherlands. It is a densely populated country located in
            Western Europe with three island territories in the Caribbean. The
            European part of the Netherlands borders Germany to the east,
            Belgium to the south, and the North Sea to the northwest, sharing
            maritime borders with Belgium, the United Kingdom, and Germany.
          </p>
          <p className={pClass}>
            The three largest cities in the Netherlands are Amsterdam, Rotterdam
            and The Hague. Amsterdam is the country's capital, while The Hague
            holds the Dutch seat of parliament and government. The port of
            Rotterdam is the world's largest port outside East-Asia, and by far
            the largest port in Europe.
          </p>
          <p className={pClass}>
            "Netherlands" literally means "lower countries", influenced by its
            low land and flat geography, with only about 50% of its land
            exceeding one metre above sea level. Most of the areas below sea
            level are man-made. Since the late 16th century, large areas
            (polders) have been reclaimed from the sea and lakes, amounting to
            nearly 17% of the country's current land mass. With a population
            density of 412 people per km2 - 507 (January 2017) if water is
            excluded - the Netherlands is classified as a very densely populated
            country. Only Bangladesh, South Korea, and Taiwan have both a larger
            population and higher population density. Nevertheless, the
            Netherlands is the world's second-largest exporter of food and
            agricultural products, after the United States. This is partly due
            to the fertility of the soil and the mild climate. The Netherlands
            was the third country in the world to have an elected parliament,
            and since 1848 it has been governed as a parliamentary democracy and
            a constitutional monarchy, organised as a unitary state. The
            Netherlands has a long history of social tolerance and is generally
            regarded as a liberal country, having legalised abortion,
            prostitution and euthanasia, while maintaining a progressive drugs
            policy. In 2001, it became the world's first country to legalise
            same-sex marriage.
          </p>
          <p className={pClass}>
            The Netherlands is a founding member of the EU, Eurozone, G-10,
            NATO, OECD and WTO; as well as being a part of the Schengen Area and
            the trilateral Benelux Union. The country is host to the
            Organisation for the Prohibition of Chemical Weapons and five
            international courts: the Permanent Court of Arbitration, the
            International Court of Justice, the International Criminal Tribunal
            for the Former Yugoslavia, the International Criminal Court and the
            Special Tribunal for Lebanon. The first four are situated in The
            Hague, as is the EU's criminal intelligence agency Europol and
            judicial co-operation agency Eurojust. This has led to the city
            being dubbed "the world's legal capital." The country also ranks
            second highest in the world's 2016 Press Freedom Index, as published
            by Reporters Without Borders.
          </p>
          <p className={pClass}>
            The Netherlands has a market-based mixed economy, ranking 17th of
            177 countries according to the Index of Economic Freedom. It had the
            thirteenth-highest per capita income in the world in 2013 according
            to the International Monetary Fund. In 2013, the United Nations
            World Happiness Report ranked the Netherlands as the
            seventh-happiest country in the world, reflecting its high quality
            of life. The Netherlands also ranks second highest in the
            Inequality-adjusted Human Development Index.
          </p>

          <h2 className={h2Class}>Elections</h2>
          <p className={pClass}>
            General elections are planned to be held in the Netherlands to elect
            all 150 members of the House of Representatives.
          </p>
          <p className={pClass}>
            Since 2002, every cabinet has resigned before completing their full
            four-year term and five elections were held between 2002 and 2012.
            The 2012 elections saw the Labour Party (PvdA) and People's Party
            for Freedom and Democracy (VVD) go head-to-head for the position of
            prime minister, gathering enough seats in the process to form an
            absolute majority. The VVD's Mark Rutte formed a coalition
            government with the PvdA, ousting the Christian Democratic Appeal
            (CDA) from government, while the Party for Freedom (PVV) went back
            to full opposition.
          </p>
          <p className={pClass}>
            The House of Representatives, or Second Chamber (Tweede Kamer) is
            composed of 150 seats elected by proportional representation in a
            single nationwide constituency.
          </p>
          <p className={pClass}>
            Following reports from the General Intelligence and Security Service
            (AIVD) that Russian hacking groups Fancy Bear and Cozy Bear had made
            several attempts to hack into Dutch ministries, including the
            Ministry of General Affairs to gain access to secret government
            documents, Dutch Minister of the Interior and Kingdom Relations
            Ronald Plasterk announced that votes for the election would be
            counted by hand.
          </p>
          <p className={pClass}>
            Opinion polls taken before the election showed PVV competing to be
            the largest party. However, all the other main parties ruled out
            forming a coalition with PVV, which would make it virtually
            impossible for Geert Wilders to become prime minister. The SP also
            declared that it wouldn't take part in a coalition with the VVD.
          </p>
          <p className={pClass}>The top 11 Political Parties:</p>
          <table className={tableBase}>
            <thead className={headerClass}>
              <tr>
                <th className={thClass}>List</th>
                <th className={thClass}>Party</th>
                <th className={thClass}>Leader</th>
                <th className={thClass}>Seats</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td className={tdClass}>1</td>
                <td className={tdClass}>
                  VVD (People's Party for Freedom and Democracy)
                </td>
                <td className={tdClass}>Mark Rutte</td>
                <td className={tdClass}>40</td>
              </tr>
              <tr>
                <td className={tdClass}>2</td>
                <td className={tdClass}>
                  Partij van de Arbeid (P.v.d.A.) (Labour Party)
                </td>
                <td className={tdClass}>Lodewijk Asscher</td>
                <td className={tdClass}>35</td>
              </tr>
              <tr>
                <td className={tdClass}>3</td>
                <td className={tdClass}>
                  PVV (Partij voor de Vrijheid) (Freedom Party)
                </td>
                <td className={tdClass}>Geert Wilders</td>
                <td className={tdClass}>12</td>
              </tr>
              <tr>
                <td className={tdClass}>4</td>
                <td className={tdClass}>
                  SP (Socialistische Partij) (Socialist Party)
                </td>
                <td className={tdClass}>Emile Roemer</td>
                <td className={tdClass}>15</td>
              </tr>
              <tr>
                <td className={tdClass}>5</td>
                <td className={tdClass}>CDA (Christian Democratic Appeal)</td>
                <td className={tdClass}>Sybrand van Haersma Buma</td>
                <td className={tdClass}>13</td>
              </tr>
              <tr>
                <td className={tdClass}>6</td>
                <td className={tdClass}>Democraten 66 (D66) (Democrat 66)</td>
                <td className={tdClass}>Alexander Pechtold</td>
                <td className={tdClass}>12</td>
              </tr>
              <tr>
                <td className={tdClass}>7</td>
                <td className={tdClass}>ChristenUnie (Christian Union)</td>
                <td className={tdClass}>Gert-Jan Segers</td>
                <td className={tdClass}>5</td>
              </tr>
              <tr>
                <td className={tdClass}>8</td>
                <td className={tdClass}>GroenLinks (Green Left)</td>
                <td className={tdClass}>Jesse Klaver</td>
                <td className={tdClass}>4</td>
              </tr>
              <tr>
                <td className={tdClass}>9</td>
                <td className={tdClass}>SGP (Reformed Political Party)</td>
                <td className={tdClass}>Kees van der Staaij</td>
                <td className={tdClass}>3</td>
              </tr>
              <tr>
                <td className={tdClass}>10</td>
                <td className={tdClass}>
                  Partij voor de Dieren (Party for the Animals)
                </td>
                <td className={tdClass}>Marianne Thieme</td>
                <td className={tdClass}>2</td>
              </tr>
              <tr>
                <td className={tdClass}>11</td>
                <td className={tdClass}>50PLUS (Pensioners' Interest Party)</td>
                <td className={tdClass}>Henk Krol</td>
                <td className={tdClass}>1</td>
              </tr>
            </tbody>
          </table>
          <h2 className={h2Class}>Conduct of the Game</h2>
          <p className={pClass}>
            Actors should review their role and then come up with three pithy
            objectives for them to achieve in the period of the game.
          </p>
          <p className={pClass}>
            The game consists of 6 turns before the elections. The players
            should be warned the turn before the Elections so they can make
            specific campaigning arguments.
          </p>
          <p className={pClass}>
            Votes are then cast for either the "Current Political Establishment"
            which represents the normal ebb and flow of Dutch politics (whatever
            specific political parties form a Government) and that of a "Radical
            shift to the Right", represented by the politics of Geert Wilders.
          </p>
          <p className={pClass}>
            Each Actor in the game gets a single vote (including Russia), with
            additional votes being added to or lost from either the "Current
            Political Establishment" or the "Radical shift to the Right",
            depending on those who have gained or lost in popularity through the
            arguments during the game (the Facilitator will need to note these
            during the game - normally by using the "happy face" and "sad face"
            counters).
          </p>
          <p className={pClass}>
            In order to gain an overall majority, the winner must get 10 votes
            (this is unlikely as due to the electoral process in the
            Netherlands, Government by coalition is the norm).
          </p>
          <p className={pClass}>
            If a party gets a majority of seats, but not an overall majority, it
            has a turn of "off table" negotiations to form a Government. If it
            fails, the next largest party is asked to form a Government and so
            on.
          </p>
          <p className={pClass}>
            The side to successfully form a Government wins. If there is a
            "Radical shift to the Right", Russia also wins.
          </p>
          <h2 className={h2Class}>Turn Length</h2>
          <p className={pClass}>
            The game turns are intended to be a couple of weeks. Actions should
            reflect this timeframe.
          </p>
          <h2 className={h2Class}>Order of Play</h2>
          <p className={pClass}>The order of play is as follows:</p>
          <ol className={olClass}>
            <li>Hofstadt Network.</li>
            <li>Dutch Government.</li>
            <li>Saudi Arabia.</li>
            <li>New Thule.</li>
            <li>Dutch Emergency Services.</li>
            <li>Geert Wilders.</li>
            <li>Russia.</li>
          </ol>
        </div>
      </div>
    </div>,
    document.body,
  );
};
