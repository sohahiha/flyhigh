package com.qingyun.wendao.ui.navigation

/** 設計稿 action.transition 的四種轉場。 */
enum class Transition { Slide, Fade, Expand, SlideUp }

/** 畫面用的導航介面：產生的畫面與手寫畫面都只依賴它。 */
interface Nav {
    /** 前往 [route]；"back" 等同 [back]。 */
    fun go(route: String, transition: Transition = Transition.Slide)

    /** 取代目前畫面（例如戰鬥 → 戰鬥結算），返回時不會回到被取代的畫面。 */
    fun replace(route: String, transition: Transition = Transition.Fade)

    /** 底部導航切換分頁：不堆疊，回到洞府為根。 */
    fun tab(route: String)

    fun back()

    /** 清空返回堆疊後前往 [route]（例如創角完成進新手引導）。 */
    fun reset(route: String, transition: Transition = Transition.Fade)
}
