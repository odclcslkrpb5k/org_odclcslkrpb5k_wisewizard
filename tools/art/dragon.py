# The dragon, redrawn to the review: curled asleep on his hoard like a cat, chin on his crossed
# forepaws, tail wrapped round the front so the silhouette closes into a ring. One head path
# (three-quarter view, facing left: a long soft snout, a smile, a heavy-lidded sleeping eye),
# a pear-shaped body with a haunch and a tucked hind foot, cream belly plates, a wing folded along
# his flank, soft rounded spikes and short swept-back horns. Lit from above: one shade per mass on
# its lower right (clipped to the part), a highlight along the top. Silhouette line 5, inner 3.5.
INK = "#1B1430"
GREEN, SHADE, LIGHT, SNOUT = "#4CC27E", "#2F9A63", "#86E2AC", "#6AD59A"
DARK_GREEN = "#3A9E66"
CREAM, CREAM_SH = "#F3E3A6", "#D9C07A"
CORAL, CORAL_TIP = "#F2884B", "#D0632E"
HORN = "#F5E1A4"

_n = [0]
defs = []

def part(d, fill, shade=None, light=None, width=5, outline=None):
    """A filled shape: its fill, its shade and highlight kept inside it, then its outline."""
    _n[0] += 1
    cid = f"dc{_n[0]}"
    defs.append(f'<clipPath id="{cid}"><path d="{d}"/></clipPath>')
    out = f'<path d="{d}" fill="{fill}" stroke="none"/>'
    if shade:
        out += f'<path d="{shade}" fill="{SHADE if fill == GREEN else shade_of(fill)}" stroke="none" clip-path="url(#{cid})"/>'
    if light:
        out += f'<path d="{light}" fill="none" stroke="{LIGHT}" stroke-width="8" stroke-linecap="round" clip-path="url(#{cid})"/>'
    line = outline or d
    return out + f'<path d="{line}" fill="none" stroke="{INK}" stroke-width="{width}" stroke-linejoin="round" stroke-linecap="round"/>'

def shade_of(fill):
    return {CREAM: CREAM_SH, CORAL: CORAL_TIP, DARK_GREEN: "#2B7D50", HORN: "#D8BF7C"}.get(fill, SHADE)

def gumdrop(x, y, w, h):
    d = f"M{x-w} {y+8} C{x-w} {y-h*0.55} {x-w*0.35} {y-h} {x} {y-h} C{x+w*0.35} {y-h} {x+w} {y-h*0.55} {x+w} {y+8} Z"
    return part(d, CORAL, shade=f"M{x} {y-h-4} L{x+w+6} {y-h-4} L{x+w+6} {y+10} L{x+w*0.2} {y+10} Z", width=4)

def dragon():
    o = ""
    # 1. a soft contact shadow on the gold under him
    o += '<ellipse cx="1190" cy="716" rx="340" ry="30" fill="#A0640E" fill-opacity="0.45"/>'
    # 2. spikes along the back (before the body, which covers their bases)
    for (x, y, w, h) in [(1040, 556, 16, 28), (1110, 526, 19, 34), (1190, 506, 20, 36), (1270, 494, 19, 34), (1350, 500, 17, 30), (1420, 528, 14, 24)]:
        o += gumdrop(x, y, w, h)
    # 3. the far forepaw, in shadow
    o += part("M1000 704 C1004 690 1030 688 1050 694 C1062 700 1060 724 1046 730 L1010 732 C998 728 996 714 1000 704 Z", DARK_GREEN, width=4)
    # 4. the body: a pear, its weight at the back, its bottom flattened into the coins
    body = "M1000 690 C990 640 990 590 1010 555 C1070 505 1200 480 1330 490 C1430 500 1482 570 1476 640 C1472 682 1460 708 1440 714 L1030 716 C1010 714 1000 704 1000 690 Z"
    o += part(body, GREEN, shade="M1000 650 C1200 676 1360 660 1490 600 L1500 760 L980 760 Z",
              light="M1030 548 C1100 510 1220 492 1330 500")
    # 5. the haunch and the tucked hind foot
    o += f'<ellipse cx="1345" cy="615" rx="110" ry="85" fill="{GREEN}"/>'
    o += f'<path d="M1300 700 C1350 704 1440 690 1452 640 C1460 610 1450 580 1430 560 L1460 560 L1470 720 L1300 720 Z" fill="{SHADE}" clip-path="url(#dc_haunch)"/>'
    defs.append('<clipPath id="dc_haunch"><ellipse cx="1345" cy="615" rx="110" ry="85"/></clipPath>')
    o += f'<path d="M1250 590 C1238 620 1244 656 1270 682" fill="none" stroke="{INK}" stroke-width="3.5" stroke-linecap="round"/>'
    o += part("M1240 712 C1236 694 1250 684 1270 684 L1330 686 C1346 690 1350 710 1340 724 C1334 732 1320 734 1306 732 L1258 730 C1246 728 1240 722 1240 712 Z", GREEN, width=4)
    o += f'<path d="M1262 712 C1262 722 1268 728 1276 728 M1284 714 C1284 724 1290 730 1298 730" fill="none" stroke="{INK}" stroke-width="3"/>'
    for cx in (1248, 1270, 1292):
        o += f'<path d="M{cx-4} 724 C{cx-10} 728 {cx-12} 734 {cx-8} 738 C{cx-2} 736 {cx+2} 730 {cx-4} 724 Z" fill="{CREAM}" stroke="{INK}" stroke-width="2.5"/>'
    # 6. the tail, from the rump, down and forward along the front, tapering to a coral spade
    tail = ("M1462 600 C1500 640 1498 704 1450 736 C1390 772 1260 784 1130 776 C1060 772 1000 766 968 752 "
            "C960 748 958 740 966 738 C1000 744 1070 750 1130 752 C1250 756 1360 744 1410 716 C1440 698 1446 660 1430 632 Z")
    o += part(tail, GREEN, shade="M960 760 C1100 772 1300 776 1460 726 L1520 800 L940 800 Z", light="M1440 640 C1470 680 1450 720 1400 736")
    o += part("M968 752 C944 760 926 752 920 738 C930 728 948 724 966 738 C974 742 974 750 968 752 Z", CORAL, width=4)
    for (x, y) in [(1300, 770), (1180, 776)]:
        o += gumdrop(x, y - 2, 10, 16)
    # 7. cream belly plates along the chest and underside
    band = "M1010 600 C1000 640 1004 682 1032 700 C1100 710 1180 712 1236 704 C1180 694 1100 690 1056 676 C1034 660 1028 630 1032 600 Z"
    o += part(band, CREAM, shade="M1000 680 L1240 690 L1240 720 L990 720 Z", width=3.5)
    o += f'<path d="M1012 628 L1034 630 M1010 656 L1036 660 M1028 684 L1052 680 M1090 698 L1096 688 M1150 702 L1154 694" fill="none" stroke="{INK}" stroke-width="3"/>'
    # 8. the wing, folded along his flank: the membrane hangs from the wing arm, fingers from the wrist
    membrane = ("M1080 572 L1190 508 L1390 538 C1380 580 1352 604 1330 616 C1306 592 1278 598 1250 626 "
                "C1226 598 1192 596 1162 612 C1140 594 1110 586 1080 572 Z")
    o += part(membrane, DARK_GREEN, shade="M1070 600 C1200 610 1300 620 1400 580 L1400 640 L1070 640 Z", width=4)
    o += f'<path d="M1190 508 L1326 606 M1190 508 L1250 614 M1190 508 L1166 602" fill="none" stroke="{INK}" stroke-width="3.5" stroke-linecap="round"/>'
    arm = "M1070 565 C1110 540 1150 516 1190 505 C1260 506 1330 516 1390 535"
    o += f'<path d="{arm}" fill="none" stroke="{INK}" stroke-width="30" stroke-linecap="round" stroke-linejoin="round"/>'
    o += f'<path d="{arm}" fill="none" stroke="{GREEN}" stroke-width="20" stroke-linecap="round" stroke-linejoin="round"/>'
    o += f'<path d="M1080 568 C1120 548 1160 526 1192 515 C1260 516 1330 524 1386 543" fill="none" stroke="{SHADE}" stroke-width="6" stroke-linecap="round"/>'
    o += part("M1186 498 C1192 482 1204 476 1212 480 C1208 488 1202 496 1198 506 Z", CREAM, width=3)
    # 10. horns, short and swept back (before the head)
    o += part("M948 540 C956 510 986 490 1022 488 C1004 498 990 514 978 546 Z", HORN, shade="M990 480 L1030 480 L990 560 L970 560 Z", width=4)
    o += f'<path d="M962 524 L976 530 M976 506 L988 514" fill="none" stroke="{INK}" stroke-width="3"/>'
    o += part("M918 548 C920 520 944 500 974 496 C958 506 948 522 942 552 Z", HORN, width=4)
    # the near forearm, from the shoulder down (behind the head; only the paw comes in front)
    o += part("M1026 604 C1040 640 1030 684 1002 706 C990 712 968 712 952 704 C972 686 986 652 990 608 Z", GREEN, width=5)
    # 9 + 11. one head path: neck into the body, skull, and a long soft snout facing left
    head = ("M1040 560 C1030 540 1000 522 960 522 C930 522 906 536 892 558 C870 566 840 572 816 584 "
            "C796 592 786 604 786 618 C786 640 800 652 822 654 C860 660 900 668 934 668 "
            "C970 668 1000 662 1030 676 Z")
    o += part(head, GREEN, shade="M800 640 C880 656 960 650 1040 640 L1040 690 L780 690 Z",
              light="M900 548 C930 528 980 524 1020 540", outline=head.replace(" Z", "").replace("M1040 560 ", "M1040 560 "))
    o += f'<path d="M820 600 C850 588 880 584 900 590 C890 612 860 630 826 636 C808 634 800 620 820 600 Z" fill="{SNOUT}" stroke="none"/>'
    # nostrils on top of the nose, a smile, the closed eye with its heavy lid, a brow, a blush
    o += f'<path d="M806 598 C810 594 816 594 818 598 M824 592 C828 588 834 588 836 592" fill="none" stroke="{INK}" stroke-width="3.5" stroke-linecap="round"/>'
    o += f'<path d="M818 642 C850 652 890 656 924 652 C932 650 938 644 940 638" fill="none" stroke="{INK}" stroke-width="4" stroke-linecap="round"/>'
    o += f'<path d="M898 580 C904 564 930 562 940 578 C930 586 908 588 898 580 Z" fill="{SHADE}" stroke="none"/>'
    o += f'<path d="M898 582 C908 594 930 594 940 580" fill="none" stroke="{INK}" stroke-width="6" stroke-linecap="round"/>'
    o += f'<path d="M940 580 L950 574" fill="none" stroke="{INK}" stroke-width="4" stroke-linecap="round"/>'
    o += f'<path d="M896 560 C910 550 934 550 948 560" fill="none" stroke="{INK}" stroke-width="3.5" stroke-linecap="round"/>'
    o += f'<ellipse cx="918" cy="618" rx="14" ry="8" fill="#FF9AA2" fill-opacity="0.9"/>'
    # 12. the near forepaw, the chin resting on it (it overlaps the jaw, not touching it)
    paw = "M872 690 C872 668 894 656 924 656 L986 660 C1006 666 1010 700 996 716 C990 724 978 728 960 728 L892 730 C878 728 870 712 872 690 Z"
    o += part(paw, GREEN, shade="M860 712 L1010 704 L1010 740 L860 740 Z")
    o += f'<path d="M896 700 C894 712 900 722 908 724 M924 700 C922 712 928 722 936 726" fill="none" stroke="{INK}" stroke-width="3"/>'
    for cx in (880, 906, 934):
        o += f'<path d="M{cx} 716 C{cx-8} 720 {cx-10} 728 {cx-6} 732 C{cx} 730 {cx+4} 724 {cx} 716 Z" fill="{CREAM}" stroke="{INK}" stroke-width="2.5"/>'
    # 14. coins in front of him: he sits in the hoard, not before it
    coins = [(1080, 744), (1130, 790), (1210, 794), (1290, 790), (1370, 774), (1440, 752), (1020, 760), (900, 748), (1500, 740), (1160, 760)]
    for (x, y) in coins:
        o += f'<ellipse cx="{x}" cy="{y}" rx="18" ry="7" fill="#FFD54F" stroke="{INK}" stroke-width="3"/>'
    for (x, y) in [(860, 756), (1480, 770)]:
        for k in range(3):
            o += f'<ellipse cx="{x}" cy="{y - k*9}" rx="18" ry="7" fill="#FFD54F" stroke="{INK}" stroke-width="3"/>'
    # 15. asleep: Z z z rising up and to the right, away from the wizard
    for (x, y, sz) in [(990, 470, 46), (1040, 420, 36), (1080, 380, 28)]:
        o += f'<text x="{x}" y="{y}" font-family="DejaVu Sans" font-weight="bold" font-size="{sz}" fill="#FFFFFF" stroke="{INK}" stroke-width="5" paint-order="stroke">Z</text>'
    return "".join(defs), o
