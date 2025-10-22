import { createSlice } from "@reduxjs/toolkit";
import HofstadtNetwork from "../assets/hofstadt-network.png";
import DutchGovernment from "../assets/dutch-government.png";
import SaudiArabia from "../assets/saudi-arabia.png";
import NewThule from "../assets/new-thule.png";
import GeertWilders from "../assets/geert-wilders.png";
import DutchEmergencyServices from "../assets/dutch-emergency-services.png";
import Russia from "../assets/russia.png";

const rolesConfig = [
  {
    roleImageSrc: HofstadtNetwork,
    roleName: "Hofstad Network",
    backgroundStory: `Hofstad Network is labelled by Interpol as a terrorist organization of mostly young Dutch of mainly North African
ancestry. The name "Hofstad" was originally the codename the Dutch secret service AIVD used for the network and
leaked to the media. The name likely refers to the nickname of the city of The Hague, where some of the terrorists
live.
 <br/> <br/>
The network is said to have links to networks in Spain and Belgium. Among their contacts is Abdeladim Akoudad,
also known as Naoufel, one of the suspects of the Casablanca Attacks. The group is influenced by the ideology of
Takfir wal-Hijra. Redouan al-Issar, also known as "The Syrian" is the suspected spiritual leader of the group. Most
media attention is attracted by Mohammed Bouyeri, sentenced to life imprisonment for murdering Dutch film
director Theo van Gogh and by Samir Azzouz, suspected of planning terrorist attacks on the Dutch parliament and
several strategic targets such as the national airport and a nuclear reactor. The group is also suspected of planning to
kill several members of government and parliament.`,
  },
  {
    roleImageSrc: DutchGovernment,
    roleName: "The Dutch Coalition Government",
    backgroundStory: `The Second Rutte cabinet, also called the Rutte-Asscher cabinet has been the executive branch of the Dutch government since 5 November 2012. The cabinet is formed by the political parties People's Party for Freedom and Democracy (VVD) and Labour Party (PvdA) after the Dutch general election of 2012. The cabinet is a grand coalition cabinet in the House of Representatives. People's Party for Freedom and Democracy (VVD) is a conservative-liberal political party. The VVD supports private enterprise in the Netherlands and is an economically liberal party. After the fourth Balkenende cabinet was formed (22 February 2007), the VVD was the second-largest opposition party in the House of Representatives. 
     <br/> <br/>
    During the Dutch general-election of 2010 the VVD obtained the highest number of votes cast and came to occupy 31 of the 150 seats in the House of Representatives. The VVD was the senior party in a centre-right minority government coalition together with the Christian Democratic Appeal (CDA) under the leadership of VVD party leader Mark Rutte. Rutte has been the leader of the VVD since 31 May 2006.
     <br/> <br/>
    Labour Party (PvdA) is a social-democratic political party in the Netherlands. Since 5 November 2012, the PvdA has governed in coalition with the People's Party for Freedom and Democracy (VVD). They have a more socialist view than the VVD and seek to obtain concessions from their coalition partners and advance more socialist policies.`,
  },
  {
    roleImageSrc: SaudiArabia,
    roleName: "Saudi Arabia",
    backgroundStory: `Saudi Arabia arguably remains the most prolific sponsor of international Islamist terrorism, allegedly supporting
groups as disparate as the Afghanistan Taliban, Al Qaeda, Lashkar-e-Taiba (LeT) and the Hofstad Network.
<br/>  <br/>
Saudi Arabia is said to be the world's largest source of funds and promoter of Salafist jihadism, which forms the
ideological basis of terrorist groups such as al-Qaeda, Taliban, ISIS and others. Donors in Saudi Arabia constitute the
most significant source of funding to Sunni terrorist groups worldwide, according to Hillary Clinton. According to a
secret December 2009 paper signed by the US secretary of state, "Saudi Arabia remains a critical financial support
base for al-Qaida, the Taliban, LeT and other terrorist groups."
<br/>  <br/>
Starting in the mid-1970s the Islamic resurgence was funded by an abundance of money from Saudi Arabian oil
exports. The tens of billions of dollars in "petro-Islam" largess obtained from the recently heightened price of oil
funded an estimated "90% of the expenses of the entire faith."
 <br/> <br/>
The interpretation of Islam promoted by this funding was the strict, conservative Saudi-based Wahhabism or
Salafism. In its harshest form it preached that Muslims should not only "always oppose" infidels "in every way," but
"hate them for their religion ... for Allah's sake," that democracy "is responsible for all the horrible wars of the 20th
century," that Shia and other non-Wahhabi Muslims were "infidels", etc. According to former Prime Minister of
Singapore Lee Kuan Yew, while this effort has by no means converted all, or even most, Muslims to the Wahhabist
interpretation of Islam, it has done much to overwhelm more moderate local interpretations of Islam in Southeast
Asia, and to pitch the Saudi-interpretation of Islam as the "gold standard" of religion in minds of Muslims across the
globe.
 <br/> <br/>
While the Saudi government denies claims that it exports religious or cultural extremism, it is argued that by its
nature, Wahhabism encourages intolerance and promotes terrorism. Former CIA director James Woolsey described
it as "the soil in which Al-Qaeda and its sister terrorist organizations are flourishing." In 2015, Sigmar Gabriel, Vice-
Chancellor of Germany, accused Saudi Arabia of supporting intolerance and extremism, saying: "Wahhabi mosques
are financed all over the world by Saudi Arabia. In Germany, many dangerous Islamists come from these
communities." In May 2016, The New York Times editorialised that the kingdom allied to the U.S. had "spent untold
millions promoting Wahhabism, the radical form of Sunni Islam that inspired the 9/11 hijackers and that now
inflames the Islamic State".`,
  },
  {
    roleImageSrc: NewThule,
    roleName: "New Thule",
    backgroundStory: `New Thule is an ultra-right-wing neo-Nazi movement whose principals are: Strong leadership, the absolute power of
the State, a clear social order, and survival of the fittest. The believe that Democracy is just pandering to the ignorant
and uninformed, what is needed is an ethnically pure, strong Leader with a clear vision and the power to get things
done. Inferior people and foreigners need to know their place in society. The right-wing movement is, however,
factional with multiple sub-groups competing for their own agendas.`,
  },
  {
    roleImageSrc: DutchEmergencyServices,
    roleName: "The Dutch Emergency Services",
    backgroundStory: `National Police Corps, divided into ten regional units and a central unit, and the Royal Marechaussee, a gendarmerie. Law enforcement in the Netherlands operates primarily through governmental police agencies. The law enforcement purposes of these agencies are the investigation of suspected criminal activity, referral of the results of investigations to the courts, and the temporary detention of suspected criminals pending judicial action. Law enforcement agencies, to varying degrees at different levels of government and in different agencies, are also commonly charged with the responsibilities of deterring criminal activity and preventing the successful commission of crimes in progress. The Chief of Police in the Netherlands is, since March 1, 2016, Erik Akerboom.
 <br/> <br/>
Since a few years, the majority of local councils employ their own enforcement officers or "Handhaving". These officers have Special Enforcement Officer (SEO) status and therefore have some limited police powers (detaining suspects, asking for identification, making warrantless arrests, issuing fines within their power of offences, and using force). The majority of officers have the authority to carry and use handcuffs, which can only be issued to officers who have the power to use force. A few councils also issue their officers, with permission from the Ministry of Safety and Justice, police batons and occasionally pepper spray. Their main task is to enforce local ordinances, municipal code infractions, nuisances caused by non-criminal youth, and several light traffic offences. All these tasks are sometimes called "Enforcing the Small Standard", meaning offences without a criminal undertone and enforcing non-threatening situations.
 <br/> <br/>
A lack of clear organisational control has concerned planners. There is a worry that in the event of a terrorist emergency, the different organisations would not be able to coordinate effectively.
 <br/> <br/>
The Royal Netherlands Army is the land forces element of the military of the Netherlands. The Royal Netherlands Army was raised on 9 January 1814—however, its origins date back to 1572, when the so-called Staatse Leger was raised. Therefore, the Netherlands has one of the oldest standing armies in the world, dating back to the 16th century. It fought during the Napoleonic Wars, World War II, the Indonesian War of Independence, the Korean War, and served with NATO on the Cold War frontiers in Germany from the 1950s to the 1990s.
 <br/> <br/>
Since 1990, the army has deployed to the Iraq War from 2003 and the War in Afghanistan, as well as a number of United Nations peacekeeping deployments, notably with UNIFIL in Lebanon, and UNPROFOR in Bosnia-Herzegovina in 1992–1995.
 <br/> <br/>
Two of three Dutch Army Brigades are now under German command. In 2014, the 11th Airmobile Brigade was integrated into the German Division of Fast Forces (DSK). Also, the Dutch 43rd Mechanized Brigade will be integrated into the 1st Panzer Division (Bundeswehr) of the German army, with the integration starting at the beginning of 2016 and the unit becoming operational at the end of 2019. The Dutch-German military cooperation is seen as an example for setting up a European defence union.
 <br/> <br/>
Lack of funding for training and the removal of all tanks from the Dutch Army has reduced morale and affected the readiness of units.`,
  },
  {
    roleImageSrc: GeertWilders,
    roleName: "Geert Wilders",
    backgroundStory: `Geert Wilders is a Dutch politician who is the founder and leader of the Party for Freedom. Wilders is the
parliamentary group leader of his party in the Dutch House of Representatives. Wilders is best known for his
criticism of Islam; his views have made him a controversial figure in the Netherlands and abroad, and since 2004 he
has been protected at all times by armed bodyguards.
 <br/> <br/>
Wilders travels to Israel and neighbouring Arab countries as a young adult helped form his political views. Wilders
worked as a speechwriter for the conservative-liberal People's Party for Freedom and Democracy, and later served
as parliamentary assistant to party leader Frits Bolkestein from 1990 to 1998. He was elected to the Utrecht city
council in 1996, and later to the House of Representatives. Citing irreconcilable differences over the party's position
on the accession of Turkey to the European Union, he left the VVD in 2004 to form his own party, the Party for
Freedom.
 <br/> <br/>
Wilders has campaigned to stop what he views as the "Islamisation of the Netherlands". He has compared the Quran
to Mein Kampf and has campaigned to have the book banned in the Netherlands. He advocates ending immigration
from Muslim countries, and supports banning the construction of new mosques. Wilders was a speaker at the Facing
Jihad Conference held in Jerusalem in 2008, which discussed the dangers of jihad, and has called for a hard line
against what he called the "street terror" exerted by minorities in Dutch cities. His controversial 2008 film featuring
his views on Islam, Fitna, received international attention. He has been described in the media as populist and
labelled far-right, although this is disputed by other observers. Wilders, who long refused to align himself with
European far-right leaders such as Jean-Marie Le Pen and Jörg Haider and expressed concern about being "linked
with the wrong rightist fascist groups", views himself as a right-wing liberal.`,
  },

  {
    roleImageSrc: Russia,
    roleName: "Russia",
    backgroundStory: `Russia is entering a period of growing competition and tension in its relations with Europe and the United States.
The Russia of today is more assertive, unpredictable and in many ways more dangerous than during the latter Cold
War years.
 <br/> <br/>
Russia’s leadership after Nikita Khrushchev was ousted in 1964 was essentially cautious and conservative. Moscow
still paid lip service to world revolution, but in practice the Kremlin was more interested in enhancing “strategic
stability” and reducing the risks of nuclear war than in fomenting major political upheaval in the West. Beyond
Europe, and especially in the Third World, Moscow relied on proxies like Cuba to advance its cause.
 <br/> <br/>
Under Vladimir Putin, Russia has become a revisionist state. He believes that the European security system that
emerged at the end of the Cold War is oriented against Russia and does not adequately reflect Russian interests and
political ambitions. His go`,
  },
];

const MAX_MEMBERS = 3;
const MAX_OBJECTIVES = 3;

const initialState = {
  roles: rolesConfig.map((role) => ({
    ...role,
    members: new Array(MAX_MEMBERS).fill(null),
    objectives: [],
    smileyCount: 0,
    sadCount: 0,
  })),
};

const rolesSlice = createSlice({
  name: "roles",
  initialState,
  reducers: {
    updateRoleMembers(state, action) {
      console.log("Updating role members", action.payload);
      const { roleName, members } = action.payload;
      const role = state.roles.find((role) => role.roleName === roleName);
      if (role) {
        role.members = members;
      }
    },

    addMember(state, action) {
      const { username, roleName, slotNumber } = action.payload;

      console.log("Adding member", username, roleName, slotNumber);

      // Remove the player from all roles by setting their slot to null if found
      state.roles.forEach((role) => {
        role.members = role.members.map((member) =>
          member && member.username === username ? null : member,
        );
      });

      // Find the target role based on the provided roleName
      const newRole = state.roles.find((role) => role.roleName === roleName);

      if (newRole) {
        // Check if the provided slotNumber is within the valid range of members array
        if (slotNumber >= 0 && slotNumber < newRole.members.length) {
          // Verify that the specified slot is empty (i.e., null)
          if (newRole.members[slotNumber] === null) {
            // Place the player in the specified slot
            newRole.members[slotNumber] = { username: username };
            console.log("newRole.members", newRole.members);
            // Check if the role has a maximum number of members
          } else {
            console.warn(
              `Slot ${slotNumber} in role ${newRole.roleName} is already occupied`,
            );
          }
        } else {
          console.warn(
            `Provided slotNumber ${slotNumber} is invalid for role ${newRole.roleName}`,
          );
        }
      }
    },

    removeMember(state, action) {
      const { memberName } = action.payload;
      console.log("Removing member", memberName);
      state.roles.forEach((role) => {
        role.members = role.members.map((member) =>
          member && member.username === memberName ? null : member,
        );
      });
    },

    addObjective(state, action) {
      const { roleName, objective } = action.payload;
      const role = state.roles.find((role) => role.roleName === roleName);

      if (role) {
        if (!role.objectives) {
          role.objectives = [];
        }

        if (role.objectives.includes(objective)) {
          console.warn(
            `Objective "${objective}" already exists for ${roleName}`,
          );
          return;
        }

        if (role.objectives.length < MAX_OBJECTIVES) {
          role.objectives.push(objective);
        } else {
          console.warn(
            `Cannot add more than ${MAX_OBJECTIVES} objectives for ${roleName}`,
          );
        }
      }
    },

    removeObjective(state, action) {
      const { roleName, objective } = action.payload;
      const role = state.roles.find((role) => role.roleName === roleName);

      if (role && role.objectives) {
        role.objectives = role.objectives.filter((obj) => obj !== objective);
      }
    },

    setFace(state, action) {
      const { roleName, smileyCount, sadCount } = action.payload;
      const role = state.roles.find((role) => role.roleName === roleName);
      if (role) {
        role.smileyCount = smileyCount || 0;
        role.sadCount = sadCount || 0;
      }
    },

    addSmileyFace(state, action) {
      const { roleName } = action.payload;
      const role = state.roles.find((role) => role.roleName === roleName);
      if (role) {
        role.smileyCount = (role.smileyCount || 0) + 1;
      }
    },

    removeSmileyFace(state, action) {
      const { roleName } = action.payload;
      const role = state.roles.find((role) => role.roleName === roleName);
      if (role && role.smileyCount > 0) {
        role.smileyCount -= 1;
      }
    },

    addSadFace(state, action) {
      const { roleName } = action.payload;
      const role = state.roles.find((role) => role.roleName === roleName);
      if (role) {
        role.sadCount = (role.sadCount || 0) + 1;
      }
    },

    removeSadFace(state, action) {
      const { roleName } = action.payload;
      const role = state.roles.find((role) => role.roleName === roleName);
      if (role && role.sadCount > 0) {
        role.sadCount -= 1;
      }
    },
    loadRolesDTO(state, action) {
      const incomingRoles = action.payload;

      console.log("loadRolesDTO: incomingRoles", incomingRoles);

      if (!Array.isArray(incomingRoles)) {
        console.warn("loadRolesDTO: expected an array of roles");
        return;
      }

      state.roles = rolesConfig.map((baseRole) => {
        const matched = incomingRoles.find(
          (r) => r.roleName === baseRole.roleName,
        );

        return {
          ...baseRole,
          members: matched?.members || new Array(MAX_MEMBERS).fill(null),
          objectives: matched?.objectives || [],
          smileyCount: matched?.smileyCount || 0,
          sadCount: matched?.sadCount || 0,
        };
      });
    },
  },
});

export const {
  updateRoleMembers,
  addMember,
  removeMember,
  addObjective,
  removeObjective,
  setFace,
  addSmileyFace,
  removeSmileyFace,
  addSadFace,
  removeSadFace,
  loadRolesDTO,
} = rolesSlice.actions;
export default rolesSlice.reducer;
