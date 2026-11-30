package id.harissabil.kompyouter.core.kompydex

import id.harissabil.kompyouter.core.game.MicrogameId

enum class Diagram { PhotoInEnvelopes, Junction, BrickWall, NumberedGap, NameToAddress, CrowdedRoad }

sealed interface CardDetail {
    val number: Int
    val title: String

    data class Concept(
        override val number: Int,
        override val title: String,
        val explanation: String,
        val inRealLife: String,
        val diagram: Diagram,
        val foundIn: String,
    ) : CardDetail

    data class Character(
        override val number: Int,
        override val title: String,
        val part: String,
        val bio: String,
        val fact: String,
    ) : CardDetail

    data class Boss(
        override val number: Int,
        override val title: String,
        val line: String,
        val quote: String,
    ) : CardDetail

    data class Item(
        override val number: Int,
        override val title: String,
        val text: String,
    ) : CardDetail
}

object Cards {
    val details: Map<Int, CardDetail> =
        listOf(
            CardDetail.Concept(
                12,
                "Packets",
                "Data sent over a network is cut into small pieces called **packets**. Each one carries the address it's going to.",
                "one photo you send can travel as hundreds of packets.",
                Diagram.PhotoInEnvelopes,
                "Packet Rush.",
            ),
            CardDetail.Concept(
                13,
                "Routing",
                "A **router** reads each packet's address and sends it on toward its destination. If packets arrive faster than it can send them, its queue fills and some get dropped.",
                "your home Wi-Fi box is a router.",
                Diagram.Junction,
                "Packet Rush (second clear).",
            ),
            CardDetail.Concept(
                14,
                "Firewalls",
                "A firewall checks traffic against rules and blocks what isn't allowed. It's a guard at the door, not a cure for everything.",
                "your phone and laptop both run a firewall.",
                Diagram.BrickWall,
                "Firewall.",
            ),
            CardDetail.Concept(
                15,
                "TCP",
                "TCP numbers the data it sends. The receiver puts it back in order, notices gaps, and asks for exactly the missing piece again.",
                "TCP is why a downloaded file arrives complete even when the network drops packets.",
                Diagram.NumberedGap,
                "Lost Packet.",
            ),
            CardDetail.Concept(
                16,
                "DNS",
                "Computers find each other by number addresses, but people remember names. **DNS** is the internet's phonebook that turns a name into an address.",
                "typing a website name starts a DNS lookup before the page loads.",
                Diagram.NameToAddress,
                "Name Lookup.",
            ),
            CardDetail.Concept(
                17,
                "Network congestion",
                "When too much traffic hits the same links, everything slows and packets get lost. Networks slow senders down to clear the jam.",
                "video calls get choppy when everyone at home is streaming.",
                Diagram.CrowdedRoad,
                "Boss: Traffic Jam.",
            ),
            CardDetail.Character(
                37,
                "Pax",
                "router",
                "Delivers anything, anywhere. Mostly the right place.",
                "A packet usually holds about 1,500 bytes or less: big files travel as many packets.",
            ),
            CardDetail.Boss(
                43,
                "Traffic Jam",
                "The internet does this all day: routing good traffic and filtering bad traffic, at the same time.",
                "That's... a LOT of packets.",
            ),
            CardDetail.Item(49, "Docks fragment", "Arrived by express. Right address, for once."),
        ).associateBy { it.number }

    val whatJustHappened: Map<MicrogameId, String> =
        mapOf(
            MicrogameId.PacketRush to
                "Real **routers** do this millions of times a second. When their queues fill up, packets get dropped, and your video call stutters.",
            MicrogameId.Firewall to
                "You were a **firewall**. It checks every packet against rules and blocks the ones that don't belong.",
            MicrogameId.LostPacket to
                "That's how **TCP** works. Data is numbered, so the receiver can spot a gap and ask for exactly the missing piece again.",
            MicrogameId.NameLookup to
                "You did a **DNS** lookup. Every time you type a website name, a computer looks up the number address behind it.",
            MicrogameId.TrafficJam to
                "The internet does this all day: routing good traffic and filtering bad traffic, at the same time.",
        )
}
