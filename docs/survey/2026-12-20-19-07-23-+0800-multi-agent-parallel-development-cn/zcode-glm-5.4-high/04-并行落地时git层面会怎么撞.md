# 04 并行落地时 git 层面会怎么撞

> **状态**: **frozen**. 写下的结论不改, 后来的更正留在原处.  
> 调查者 ZCode, 模型 GLM-5.4, effort high, 调查日期 2026-12-20.

这一篇在沙盘里跑了四个小实验.  
沙盘是 `.agents/temp/2026-12-20-19-07-23-+0800-multi-agent-parallel-development/git-probe/` 下的一次性小仓库,  
git 版本 2.56.1.windows.1. 沙盘里的基线分支也叫 `develop`, 临时分支也叫 `wip/...`, 跟仓库规则里的叫法一致.  
下面的命令省略了 `-c user.name=... -c user.email=...` 这两个只给沙盘用的参数.  
调查当天真实发生的两件事另见 [05 调查当天真实发生的两件事](05-调查当天真实发生的两件事.md).

## 结论

1. 两个 agent 各自在同一张表的末尾加一行, 后落地的那个合不进去: 快进被拒, 普通合并报冲突.  
   规则要求落完后 `git diff` 为空, 别人先落了地, 这句检查还会对一个没做错的 agent 报假警. 已验证 (实验一).
1. git 只比文本. 两边改的不是同一个文件, 合并干干净净, 合起来却调用了一个已经不存在的函数.  
   已验证 (实验二的输出). 合并后编译会不会红没有跑, 那一半是假设.
1. 两个 agent 共用一个工作树时, 后来的 agent 从前一个 agent 的分支上切分支, 连没提交的文件也跟着走. 已验证 (实验三).
1. 新开的 worktree 里没有不进 git 的文件. 已验证 (实验四).

## 规则预设了什么

落地的规矩只有几句, 都默认 "切出去之后, 原来那条分支没动过":

- 普通改动: "这些提交落在切出它的那条分支上 ... 落完核 `git diff wip/<临时分支名> <切出它的分支>` 为空,  
  再删掉这条临时分支" (`12-Git.md:29-30`).
- spec 流程: 同样核 `git diff wip/<spec 目录名> <正式分支>` 为空,  
  "树不一样就是重排漏了或者搬错了" (`18-review循环与执行.md:90-92`).
- 实际做法也对得上: 最近 30 条 reflog 里 6 次合并,  
  其中 5 次是 `merge wip/...: Fast-forward` (已验证, `git reflog -30 --format='%gs'`).

这个默认在一个人干活时永远成立. 两个 agent 同时切出, 同时干完, 它就不成立了. 下文 `12-Git.md:29` 这种写法指  
`docs/agents-cn/12-Git.md` 第 29 行, 其余文件名同理.

## 实验一: 两家同时往表尾加行

```bash
git init -q -b develop r1 && printf '# 表\n| 调查者 | 模型 |\n|---|---|\n| 甲 | M1 |\n' > README.md && git add -A && git commit -qm base
git switch -qc wip/a && printf '| A | M |\n' >> README.md && git commit -qam "A adds a row"
git switch -qc wip/b develop && printf '| B | M |\n' >> README.md && git commit -qam "B adds a row"
git switch -q develop && git merge --ff-only wip/a && git diff --stat wip/b develop
git merge --ff-only wip/b; git merge wip/b; git merge-tree --write-tree develop wip/b
```

输出里要紧的四处:

```text
fatal: Not possible to fast-forward, aborting.
CONFLICT (content): Merge conflict in README.md
 README.md | 2 +-   1 file changed, 1 insertion(+), 1 deletion(-)   (这是 git diff --stat wip/b develop)
git merge-tree --write-tree 退出码: 1
```

仓库里要往表尾加行的地方不少: `docs/survey/README.md` 的主题表, `docs/spec/README.md` 的活动 spec 表,  
每个调查外层目录的汇总表, 问题库的类别清单. 两家同时往同一张表加行, 撞的就是这个形状.

## 实验二: 文本不撞, 意思撞

基线里 `Lib.kt` 定义 `oldName()`, `Caller.kt` 调用它. 两边各改一个文件, 先后合进 `develop`:

```bash
git switch -qc wip/a && printf 'val result = oldName()\nval second = oldName()\n' > Caller.kt && git commit -qam A
git switch -qc wip/b develop && printf 'fun newName(): Int = 1\n' > Lib.kt && git commit -qam B
git switch -q develop && git merge --no-edit wip/a >/dev/null && git merge --no-edit wip/b && grep -c oldName Caller.kt
```

```text
Merge made by the 'ort' strategy.
2
```

合并报告干净, `Caller.kt` 里却还有 2 处 `oldName`, 而 `Lib.kt` 里已经没有它的定义.  
各自单独验证都是绿的, 合起来才坏. 这一种冲突 git 报不出来, 只有合并之后再构建一次才抓得到.

## 实验三: 两个 agent 共用一个工作树

```bash
git switch -qc wip/a && echo A >> f.txt && git commit -qam A    # agent A 干完一笔
git switch -qc wip/b                                           # agent B 以为只有自己
git log --oneline develop..wip/b
echo "uncommitted" >> g.txt && git switch -q develop && ls && git status --short   # A 没提交的活, B 切了分支
```

```text
9447c7f A
f.txt
g.txt
?? g.txt
```

`wip/b` 里带着 A 那笔提交; A 没提交的 `g.txt` 在 B 切分支之后还留在工作树里.  
两家 ADE 共用一个工作树是规则明写的现状 (`14-跨端 Review.md:113`), 所以这个场景不用假设.  
规则用 "有轮在外时冻结" 挡了一部分 (`14-跨端 Review.md:110-113`), 挡的只是 review 期间.

## 实验四: 新 worktree 里缺什么

```bash
echo local > local.properties; mkdir -p .review && echo state > .review/state.md
git worktree add -q ../r4-wt -b wip/x develop
ls -a ../r4-wt     # 新 worktree 里只有 .git tracked.txt; 主工作树里还有 .review local.properties
```

对应到本仓库 (已验证):

| 不进 git 的东西 | 证据 | 新 worktree 里缺了会怎样 |
|---|---|---|
| `local.properties` | `.gitignore:7`; `app/build.gradle.kts:55-60` 从它读 release 签名, 文件不在就跳过签名配置 | release 包不签名; debug 包找不找得到 SDK 要看环境变量 (假设, 没有在 worktree 里跑过构建) |
| `.review/` 目录 | `14-跨端 Review.md:17` (目录里自带一份只写 `*` 的 `.gitignore`) | 等着被收的 review 报告, 别的 worktree 里的 agent 看不见 |
| `.agents/temp/`, `.agents/worktree/` | `.gitignore:29-30` | 对比材料, 截图这类临时产物互相看不见 |

本机环境里 `ANDROID_HOME` 是设了的 (已验证, 只看了有没有设, 没看值), 所以 debug 构建多半不受影响, 这半句是假设.

## 合起来说明什么

落到 `develop` 这个动作, 现在是一个人在一个时刻做一次, 所以从来不用排队. 多个 agent 并行之后, 落地要排队, 排队要有规矩:

- 谁先落: 按 task 在 `3-tasks.md` 里的顺序, 还是按谁先干完.
- 后落的怎么办: 先变基到新的 `develop` 上, 重跑四条 CI 命令, 再落. 现在的规则里没有 "变基" 两个字.
- 落之前能不能先探一下: `git merge-tree --write-tree develop wip/<名字>` 不动工作树就能告诉你会不会冲突  
  (已验证, 实验一退出码 1).
- 合完必须再构建一次: 实验二说明 "各自绿" 不等于 "合起来绿".
- 一个工作树同一时刻只许一个 agent 动分支. 这一条没守住会怎么样,  
  见 [05 调查当天真实发生的两件事](05-调查当天真实发生的两件事.md).
