package id.harissabil.kompyouter.core.kompydex

import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.progress.SaveData

enum class Diagram {
    BinarySwitches,
    GateSymbols,
    ClockWave,
    LightCircles,
    CarrySum,
    StovesAndCustomers,
    StarvingCustomer,
    PadlockedBox,
    KeyboardBolt,
    WaitingLoop,
    SystemLayers,
    PhotoInEnvelopes,
    Junction,
    BrickWall,
    NumberedGap,
    NameToAddress,
    CrowdedRoad,
    MainPointers,
    CrossedOutBoxes,
    TwoShelves,
    CompactedRow,
    FrameStack,
    OverflowingBox,
    ProgramPointer,
    SharedList,
    MagnifiedLine,
    LoopBack,
    MissingBracket,
    EndlessLoop,
    BookToOutput,
    KernelRings,
    CrashScreen,
}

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
                1,
                "Binary",
                "Computers store everything as switches that are on or off: 1 or 0. Each switch is worth double the one to its right, so 1011 means 8 + 2 + 1 = 11.",
                "every photo, song and message on your phone is stored as ones and zeros.",
                Diagram.BinarySwitches,
                "Bit Flip.",
            ),
            CardDetail.Concept(
                2,
                "Logic gates",
                "A gate takes on/off inputs and gives one output. AND needs both inputs on, OR needs either one, NOT flips its input.",
                "a processor contains billions of gates made of transistors.",
                Diagram.GateSymbols,
                "Gate Keeper.",
            ),
            CardDetail.Concept(
                3,
                "The clock",
                "A processor does its work in steps, and a clock signal tells it when to take the next one. Clock speed is measured in hertz: 1 GHz is a billion ticks a second.",
                "a laptop's processor ticks a few billion times every second.",
                Diagram.ClockWave,
                "Clock Tick.",
            ),
            CardDetail.Concept(
                4,
                "RGB colour",
                "Screens make colour by mixing red, green and blue light. All three at full brightness make white; none make black.",
                "zoom in close on a screen and you can see the tiny red, green and blue parts of each pixel.",
                Diagram.LightCircles,
                "Pixel Mix.",
            ),
            CardDetail.Concept(
                5,
                "The adder",
                "An adder adds two bits and passes a **carry** to the next column, just like adding numbers on paper. Chained together, adders can sum numbers of any size.",
                "every calculation your computer does goes through circuits built from adders.",
                Diagram.CarrySum,
                "Boss: Full Adder.",
            ),
            CardDetail.Character(
                33,
                "Kompy",
                "monitor",
                "Hosts the entire city. Currently in safe mode. Coping.",
                "The monitor shows what the computer is doing. Without one, you'd be guessing.",
            ),
            CardDetail.Character(
                34,
                "YOU",
                "cursor",
                "Small, brand new, and somehow always knows what to do.",
                "The cursor is how you point at things. The mouse was demonstrated publicly in 1968.",
            ),
            CardDetail.Character(
                35,
                "Bitsy",
                "one bit",
                "Can say yes. Can say no. Says both, constantly.",
                "A bit is the smallest piece of data: one 1 or one 0. Eight bits make a byte.",
            ),
            CardDetail.Boss(
                41,
                "Full Adder",
                "You built an **adder**. Chain these together and you get the part of a processor that does all its maths.",
                "1 + 1 = ...?!",
            ),
            CardDetail.Item(47, "Silicon fragment", "A shard of chip from Bitsy. Still warm. Says 1."),
            CardDetail.Concept(
                6,
                "Scheduling",
                "A computer has a few cores but hundreds of tasks. The **scheduler** gives each task a short turn and switches so fast that everything looks simultaneous.",
                "your music keeps playing while you browse because the scheduler shares the cores.",
                Diagram.StovesAndCustomers,
                "Core Juggle.",
            ),
            CardDetail.Concept(
                7,
                "Starvation",
                "A task that never gets a turn is **starving**. Good schedulers raise the priority of tasks that have waited a long time.",
                "when one app hogs the processor, the others freeze.",
                Diagram.StarvingCustomer,
                "Core Juggle (second clear).",
            ),
            CardDetail.Concept(
                8,
                "Race conditions and locks",
                "When two threads change the same data at the same moment, the result depends on who wins the race, and it's often wrong. A **lock** lets only one thread in at a time.",
                "a ticket site uses locks so two people can't buy the same seat.",
                Diagram.PadlockedBox,
                "Lock It.",
            ),
            CardDetail.Concept(
                9,
                "Interrupts",
                "Devices like the keyboard send an **interrupt** to say \"I need you now\". The processor pauses, handles it, then goes back to what it was doing.",
                "every key you press triggers an interrupt.",
                Diagram.KeyboardBolt,
                "Interrupt!.",
            ),
            CardDetail.Concept(
                10,
                "Deadlock",
                "A deadlock is a circle of waiting: A waits for B, B waits for A, and nobody moves. Breaking any link in the circle frees everyone.",
                "four cars at a four-way stop, each waiting for the car on its right.",
                Diagram.WaitingLoop,
                "Untangle.",
            ),
            CardDetail.Concept(
                11,
                "The operating system",
                "The **operating system** is the program that runs all the other programs. It shares the processor, memory and devices so apps don't fight over them.",
                "Android, Windows, macOS and Linux are operating systems.",
                Diagram.SystemLayers,
                "Boss: Dinner Rush.",
            ),
            CardDetail.Character(
                36,
                "Sched",
                "scheduler",
                "Four cores, ninety orders, zero chairs.",
                "The scheduler can switch tasks thousands of times a second.",
            ),
            CardDetail.Boss(
                42,
                "Dinner Rush",
                "That was a whole **operating system** at work: scheduling, locking and answering interrupts, all at once.",
                "Doors open in three, two...",
            ),
            CardDetail.Item(48, "Diner fragment", "Wrapped in a napkin. Smells like fries."),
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
            CardDetail.Concept(
                18,
                "Memory and references",
                "A program keeps its data in memory, and variables **point** to it. One piece of data can be pointed to by many variables.",
                "two contacts in your phone can share the same photo.",
                Diagram.MainPointers,
                "Sweep.",
            ),
            CardDetail.Concept(
                19,
                "Garbage collection",
                "The **garbage collector** follows every pointer starting from the program's variables. Anything it can't reach is garbage and its memory is reused.",
                "Kotlin, Java, Python and JavaScript all clean up memory automatically.",
                Diagram.CrossedOutBoxes,
                "Sweep (second clear).",
            ),
            CardDetail.Concept(
                20,
                "Caching",
                "Main memory is slow compared to the processor, so the processor keeps recently used data in a small, fast **cache** right next to it. Programs reuse the same data a lot, so the cache usually has it.",
                "your browser also caches images so pages you revisit load faster.",
                Diagram.TwoShelves,
                "Cache Catch.",
            ),
            CardDetail.Concept(
                21,
                "Fragmentation",
                "After lots of saving and deleting, free space ends up split into small gaps. A big file needs one long space, so data is moved together to make room.",
                "old hard drives were \"defragmented\" to speed them up.",
                Diagram.CompactedRow,
                "Defrag.",
            ),
            CardDetail.Concept(
                22,
                "The call stack",
                "Each function call puts a **frame** on top of the stack; returning takes the top one off. The last call in is always the first out.",
                "a program that calls itself forever hits a **stack overflow** and crashes.",
                Diagram.FrameStack,
                "Stack Tower.",
            ),
            CardDetail.Concept(
                23,
                "Memory leaks",
                "A leak is memory a program keeps but never uses again. It grows until the program slows down or runs out of memory.",
                "the reason restarting an app that has run for days often makes it faster.",
                Diagram.OverflowingBox,
                "Boss: Memory Leak.",
            ),
            CardDetail.Character(
                38,
                "Gary",
                "garbage collector",
                "Cleans up after everyone. Tells everyone about it.",
                "The first garbage collector was written for the Lisp language around 1959.",
            ),
            CardDetail.Boss(
                44,
                "Memory Leak",
                "A **memory leak** is memory that's never freed. Leaks pile up until a program slows down or crashes.",
                "It's leaking faster than I can sweep.",
            ),
            CardDetail.Item(50, "Memory fragment", "Found in the junk. Gary says it's \"probably yours\"."),
            CardDetail.Concept(
                24,
                "Programs",
                "A program is a list of instructions the computer follows exactly, one line at a time. It does what the code says, not what the programmer meant.",
                "every app is a program.",
                Diagram.ProgramPointer,
                "Same List?.",
            ),
            CardDetail.Concept(
                25,
                "References and copies",
                "`val b = a` doesn't copy a list: it gives the same list a second name. To get a separate list, you make a copy, like `a.toMutableList()`.",
                "sharing a link to a document versus sending a copy of it.",
                Diagram.SharedList,
                "Same List? (second clear).",
            ),
            CardDetail.Concept(
                26,
                "Bugs and debugging",
                "A bug is a mistake in code that makes it do the wrong thing. **Debugging** means comparing what the code does with what it should do until you find the line.",
                "in 1947, engineers taped a real moth found in a computer into their logbook as the \"first actual case of bug being found\".",
                Diagram.MagnifiedLine,
                "Find the Bug.",
            ),
            CardDetail.Concept(
                27,
                "Loops",
                "A loop repeats code. `for (i in 1..3)` runs three times; `for (i in 0 until 3)` also runs three times, which is exactly where off-by-one errors come from.",
                "a music app loops through every song in a playlist.",
                Diagram.LoopBack,
                "Loop Count.",
            ),
            CardDetail.Concept(
                28,
                "Syntax",
                "Every programming language has strict grammar called **syntax**. One missing bracket or quote and the program won't run at all.",
                "the red underline in a code editor is a syntax check.",
                Diagram.MissingBracket,
                "Missing Piece.",
            ),
            CardDetail.Concept(
                29,
                "Infinite loops",
                "A loop whose condition never becomes false runs forever and freezes the program. In 1936, Alan Turing proved that no program can tell, for every possible program, whether it will ever stop.",
                "an app that stops responding is often stuck in a loop.",
                Diagram.EndlessLoop,
                "Boss: Infinite Loop.",
            ),
            CardDetail.Concept(
                30,
                "Interpreters",
                "An **interpreter** reads a program and carries it out line by line. Inter is one: every Code Library question was answered by a real interpreter running inside this game.",
                "Python and JavaScript are usually run by interpreters.",
                Diagram.BookToOutput,
                "clearing the Code Library.",
            ),
            CardDetail.Character(
                39,
                "Inter",
                "interpreter",
                "Has read every program in the city. Twice. Out loud.",
                "Inter reads one line at a time. Compilers, instead, translate the whole program first.",
            ),
            CardDetail.Boss(
                45,
                "Infinite Loop",
                "A loop that never ends freezes a program. It's been proven that no tool can spot every infinite loop ahead of time.",
                "This loop has no way out. The shelves are shaking.",
            ),
            CardDetail.Item(51, "Library fragment", "Was used as a bookmark. Inter is not sorry."),
            CardDetail.Concept(
                31,
                "The kernel",
                "The **kernel** is the core of the operating system. It's the only part allowed to talk to the hardware directly.",
                "Linux is a kernel; Android is built on it.",
                Diagram.KernelRings,
                "reaching the Kernel.",
            ),
            CardDetail.Concept(
                32,
                "Kernel panic",
                "A kernel panic happens when the core of the system hits an error it can't safely recover from, so it stops everything. Stopping is safer than continuing with broken data.",
                "Windows shows a blue screen; Linux and macOS call it a kernel panic.",
                Diagram.CrashScreen,
                "Boss: Kernel Panic.",
            ),
            CardDetail.Character(
                40,
                "Glitch",
                "bug",
                "Nobody wrote it. Nobody can delete it. Yet.",
                "\"Glitch\" means a short, unexpected fault. Glitch thinks that describes it perfectly.",
            ),
            CardDetail.Boss(
                46,
                "Kernel Panic",
                "A **kernel panic** is a real crash. When the core of the system hits an error it can't recover from, it stops everything.",
                "let's see you fix all of it at once_",
            ),
            CardDetail.Item(52, "Kernel key", "Five fragments, one key. Opens the deepest part of the system."),
            CardDetail.Item(
                53,
                "Safe mode",
                "A computer starts in safe mode with only the basics, so a broken part can't stop it from starting.",
            ),
            CardDetail.Item(54, "03:14 AM", "The time Glitch struck. Three-fourteen, like the start of pi."),
            CardDetail.Item(
                55,
                "Bit flip",
                "Radiation from space can flip a single bit in memory. Important computers use memory that detects and fixes it.",
            ),
            CardDetail.Item(
                56,
                "Fuzzing",
                "Testers feed programs random, broken input on purpose to find crashes. Glitch calls this \"playing\".",
            ),
            CardDetail.Item(
                57,
                "Endianness",
                "Some computers store a number's bytes biggest-first, others smallest-first. Mix them up and numbers come out scrambled.",
            ),
            CardDetail.Item(
                58,
                "Integer overflow",
                "A number stored in a fixed number of bits wraps around when it gets too big, like a car's odometer rolling over.",
            ),
            CardDetail.Item(
                59,
                "Heisenbug",
                "A bug that disappears when you try to look at it, often because watching it changes the timing.",
            ),
            CardDetail.Item(
                60,
                "Rubber duck debugging",
                "Explaining your code line by line, even to a toy duck, is a real way programmers find bugs.",
            ),
            CardDetail.Item(
                61,
                "The mirror world",
                "Many games let players invert their controls in the settings. Glitch just doesn't ask first.",
            ),
            CardDetail.Item(
                62,
                "Patched",
                "Fixing a bug in software that's already shipped is called a **patch**. Glitch has been patched. Mostly.",
            ),
        ).associateBy { it.number }

    fun conceptLine(game: MicrogameId): Pair<String, String>? {
        val concept = Unlocks.conceptOf(game)?.let(details::get) as? CardDetail.Concept ?: return null
        return concept.title to concept.explanation.substringBefore(". ").trimEnd('.') + "."
    }

    private const val YOU = 34
    private const val YOU_AFTER_ENDING = "It was you all along. Yes, you."

    fun detail(
        number: Int,
        save: SaveData,
    ): CardDetail {
        val detail = details.getValue(number)
        return if (number == YOU && save.kernelCleared &&
            detail is CardDetail.Character
        ) {
            detail.copy(bio = YOU_AFTER_ENDING)
        } else {
            detail
        }
    }

    val whatJustHappened: Map<MicrogameId, String> =
        mapOf(
            MicrogameId.BitFlip to
                "You just counted in **binary**. Every number in a computer is stored as switches like these, each one worth double the one before.",
            MicrogameId.GateKeeper to
                "Those were **logic gates**. A processor is built from billions of tiny gates, each deciding on or off from its inputs.",
            MicrogameId.ClockTick to
                "You kept time like a **CPU clock**. A 3 GHz processor ticks three billion times a second, and every step waits for the next tick.",
            MicrogameId.PixelMix to
                "You mixed light the way your screen does. Every pixel is tiny red, green and blue lights, and brightness levels make millions of colours.",
            MicrogameId.FullAdder to
                "You built an **adder**. Chain these together and you get the part of a processor that does all its maths.",
            MicrogameId.CoreJuggle to
                "You were the **scheduler**. Your computer runs hundreds of tasks on a few cores, and it makes sure nobody waits forever.",
            MicrogameId.LockIt to
                "That was a **race condition**. When two threads change the same data at once, it gets scrambled, so programs use **locks** to take turns.",
            MicrogameId.Interrupt to
                "Those rings were **interrupts**. Every key press and mouse move asks the processor to pause its work and answer right away.",
            MicrogameId.Untangle to
                "That loop was a **deadlock**: everyone waiting for someone else. Systems break it by making one process let go.",
            MicrogameId.DinnerRush to
                "That was a whole **operating system** at work: scheduling, locking and answering interrupts, all at once.",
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
            MicrogameId.Sweep to
                "You were a **garbage collector**. Kotlin and Java programs clean memory this way: anything the program can't reach from its variables can be thrown away.",
            MicrogameId.CacheCatch to
                "That was a **cache**. Fetching from main memory is slow, so the processor keeps the things it uses most right next to it.",
            MicrogameId.Defrag to
                "You fixed **fragmentation**. Free space split into small gaps is useless for big things, so systems move data together to make room.",
            MicrogameId.StackTower to
                "That was the **call stack**. The last function called is always the first to return, which is why it's a stack.",
            MicrogameId.MemoryLeak to
                "A **memory leak** is memory that's never freed. Leaks pile up until a program slows down or crashes.",
            MicrogameId.SameList to
                "Two names can point to the same list. Change it through one name and the other sees the change too: that's a **reference**.",
            MicrogameId.FindTheBug to
                "You just **debugged** a program. Programmers spend a big part of their time doing exactly this: comparing what code does with what it should do.",
            MicrogameId.LoopCount to
                "You ran a **loop** in your head. Getting the count off by one is so common that it has a name: an **off-by-one error**.",
            MicrogameId.MissingPiece to
                "Code has strict **syntax**. One missing bracket and the computer can't even start reading the program.",
            MicrogameId.InfiniteLoop to
                "A loop that never ends freezes a program. It's been proven that no tool can spot every infinite loop ahead of time.",
        )
}
