const { Document, Packer, Paragraph, TextRun, HeadingLevel, Table, TableRow, TableCell, WidthType, AlignmentType, BorderStyle } = require('docx');
const fs = require('fs');

async function createChapter6() {
    const doc = new Document({
        sections: [{
            properties: {},
            children: [
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "第6章 系统测试",
                            bold: true,
                            size: 32,
                        }),
                    ],
                    heading: HeadingLevel.TITLE,
                    alignment: AlignmentType.CENTER,
                }),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "6.1系统功能测试",
                            bold: true,
                            size: 28,
                        }),
                    ],
                    heading: HeadingLevel.HEADING_1,
                }),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "系统的测试目的是为了验证系统是否满足预定的需求和规格，是否有良好的功能和性能，能否在各种情况下稳定的运行，是否能够满足用户对系统的期望与需求。系统测试目的也是为了发现和消除系统中存在的缺陷和错误，提高系统的质量和可靠性，保证系统的安全和稳定，减少系统的风险和成本。",
                            size: 24,
                        }),
                    ],
                }),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "系统的功能测试是一种软件测试方法，它主要关注系统是否能够实现预期的功能，是否符合用户的需求和规格。系统的功能测试通常在系统开发完成后进行，通过执行一系列的测试用例来检验系统的功能正确性、完整性、可用性、可靠性等。系统的功能测试是保证系统质量和用户满意度的重要手段。",
                            size: 24,
                        }),
                    ],
                }),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "在进行功能测试时，应注意确保测试用例覆盖了所有的功能需求。确保测试数据具有代表性，能够覆盖各种可能的情况。在执行测试时，应记录测试结果并及时报告发现的问题。在修复问题后，应进行回归测试以确保问题已被解决。",
                            size: 24,
                        }),
                    ],
                }),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "用户登录测试:",
                            bold: true,
                            size: 24,
                        }),
                    ],
                }),
                
                createTestTable("表6-1 登录测试用例", [
                    ["测试的功能", "登录管理功能"],
                    ["测试的目的", "检测登录时的各种操作的运行情况"],
                    ["测试的数据及操作", "预期的结果", "实际的结果"],
                    ["合法输入账户和密码", "登录成功", "与预期结果一致"],
                    ["账户和密码输入错误", "登录失败，返回登录界面", "与预期结果一致"],
                    ["账户输入&等非法字符", "输入失败，重新输入", "与预期结果一致"],
                ]),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "用户注册测试:",
                            bold: true,
                            size: 24,
                        }),
                    ],
                }),
                
                createTestTable("表6-2 用户注册测试用例", [
                    ["测试的功能", "用户注册功能"],
                    ["测试的目的", "检测用户注册时的各种操作的运行情况"],
                    ["测试的数据及操作", "预期的结果", "实际的结果"],
                    ["输入合法的用户信息", "注册成功，跳转到登录页面", "与预期结果一致"],
                    ["输入已存在的用户名", "注册失败，提示用户名已存在", "与预期结果一致"],
                    ["密码和确认密码不一致", "注册失败，提示密码不一致", "与预期结果一致"],
                    ["必填项为空", "注册失败，提示必填项不能为空", "与预期结果一致"],
                ]),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "失物信息管理测试:",
                            bold: true,
                            size: 24,
                        }),
                    ],
                }),
                
                createTestTable("表6-3 失物信息管理测试用例", [
                    ["测试的功能", "用于失物信息管理"],
                    ["测试的目的", "检测失物信息管理时的各种操作的运行情况"],
                    ["测试的数据及操作", "预期的结果", "实际的结果"],
                    ["查看失物信息", "显示失物信息列表", "与预期结果一致"],
                    ["新增失物信息", "新增成功", "与预期结果一致"],
                    ["修改失物信息", "修改成功", "与预期结果一致"],
                    ["删除失物信息", "成功删除", "与预期结果一致"],
                    ["搜索失物信息", "显示搜索结果", "与预期结果一致"],
                ]),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "招领信息管理测试:",
                            bold: true,
                            size: 24,
                        }),
                    ],
                }),
                
                createTestTable("表6-4 招领信息管理测试用例", [
                    ["测试的功能", "用于招领信息管理"],
                    ["测试的目的", "检测招领信息管理时的各种操作的运行情况"],
                    ["测试的数据及操作", "预期的结果", "实际的结果"],
                    ["查看招领信息", "显示招领信息列表", "与预期结果一致"],
                    ["新增招领信息", "新增成功", "与预期结果一致"],
                    ["修改招领信息", "修改成功", "与预期结果一致"],
                    ["删除招领信息", "成功删除", "与预期结果一致"],
                    ["搜索招领信息", "显示搜索结果", "与预期结果一致"],
                ]),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "管理员审核测试:",
                            bold: true,
                            size: 24,
                        }),
                    ],
                }),
                
                createTestTable("表6-5 管理员审核测试用例", [
                    ["测试的功能", "用于信息审核管理"],
                    ["测试的目的", "检测管理员审核时的各种操作的运行情况"],
                    ["测试的数据及操作", "预期的结果", "实际的结果"],
                    ["审核通过失物信息", "信息状态变为已发布", "与预期结果一致"],
                    ["审核驳回失物信息", "信息状态变为已驳回", "与预期结果一致"],
                    ["审核通过招领信息", "信息状态变为已发布", "与预期结果一致"],
                    ["审核驳回招领信息", "信息状态变为已驳回", "与预期结果一致"],
                ]),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "分类管理测试:",
                            bold: true,
                            size: 24,
                        }),
                    ],
                }),
                
                createTestTable("表6-6 分类管理测试用例", [
                    ["测试的功能", "用于物品分类管理"],
                    ["测试的目的", "检测分类管理时的各种操作的运行情况"],
                    ["测试的数据及操作", "预期的结果", "实际的结果"],
                    ["查看分类信息", "显示分类列表", "与预期结果一致"],
                    ["新增分类", "新增成功", "与预期结果一致"],
                    ["修改分类", "修改成功", "与预期结果一致"],
                    ["删除分类", "成功删除", "与预期结果一致"],
                ]),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "公告管理测试:",
                            bold: true,
                            size: 24,
                        }),
                    ],
                }),
                
                createTestTable("表6-7 公告管理测试用例", [
                    ["测试的功能", "用于系统公告管理"],
                    ["测试的目的", "检测公告管理时的各种操作的运行情况"],
                    ["测试的数据及操作", "预期的结果", "实际的结果"],
                    ["查看公告信息", "显示公告列表", "与预期结果一致"],
                    ["新增公告", "新增成功", "与预期结果一致"],
                    ["修改公告", "修改成功", "与预期结果一致"],
                    ["删除公告", "成功删除", "与预期结果一致"],
                    ["发布公告", "发布成功", "与预期结果一致"],
                ]),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "举报处理测试:",
                            bold: true,
                            size: 24,
                        }),
                    ],
                }),
                
                createTestTable("表6-8 举报处理测试用例", [
                    ["测试的功能", "用于举报信息处理"],
                    ["测试的目的", "检测举报处理时的各种操作的运行情况"],
                    ["测试的数据及操作", "预期的结果", "实际的结果"],
                    ["查看举报信息", "显示举报列表", "与预期结果一致"],
                    ["处理举报", "处理成功，状态更新", "与预期结果一致"],
                    ["驳回举报", "驳回成功", "与预期结果一致"],
                ]),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "6.2测试结果",
                            bold: true,
                            size: 28,
                        }),
                    ],
                    heading: HeadingLevel.HEADING_1,
                }),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "在进行系统功能测试之余，编写测试用例需覆盖步骤、描述、输入数据与结果等详细内容。测试时应尽可能仿真真实环境，尝试一切也许出现的异常状况，以利于后期对系统的改善。失物招领系统的功能测试，后续本该接着对系统展开性能、兼容性以及稳定性测试，然因技术问题，当前尚无法对本系统进行有关测试。",
                            size: 24,
                        }),
                    ],
                }),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "本次测试的分析图：",
                            size: 24,
                        }),
                    ],
                }),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "图6-1 测试结果分析图",
                            size: 24,
                            italics: true,
                        }),
                    ],
                    alignment: AlignmentType.CENTER,
                }),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "6.3本章小结",
                            bold: true,
                            size: 28,
                        }),
                    ],
                    heading: HeadingLevel.HEADING_1,
                }),
                
                new Paragraph({
                    children: [
                        new TextRun({
                            text: "本章节重点在于针对此次开发的系统实施功能测试分析。运用黑盒测试方式，借由测试用例图呈现出了本系统的若干重要功能，且经可视化分析获取了此次功能测试的结果，该结果显示本次测试基本上达到了既定的功能需求。",
                            size: 24,
                        }),
                    ],
                }),
            ],
        }],
    });

    const buffer = await Packer.toBuffer(doc);
    fs.writeFileSync('E:\\demo2\\第六章_系统测试.docx', buffer);
    console.log('第六章文档已生成：第六章_系统测试.docx');
}

function createTestTable(title, rows) {
    const tableRows = rows.map((row, index) => {
        if (index < 2) {
            return new TableRow({
                children: [
                    new TableCell({
                        children: [new Paragraph({
                            children: [new TextRun({ text: row[0], bold: true, size: 24 })]
                        })],
                        width: { size: 30, type: WidthType.PERCENTAGE },
                    }),
                    new TableCell({
                        children: [new Paragraph({
                            children: [new TextRun({ text: row[1], size: 24 })]
                        })],
                        width: { size: 70, type: WidthType.PERCENTAGE },
                        columnSpan: 2,
                    }),
                ],
            });
        } else if (index === 2) {
            return new TableRow({
                children: row.map(cell => new TableCell({
                    children: [new Paragraph({
                        children: [new TextRun({ text: cell, bold: true, size: 24 })]
                    })],
                    width: { size: 33, type: WidthType.PERCENTAGE },
                })),
            });
        } else {
            return new TableRow({
                children: row.map(cell => new TableCell({
                    children: [new Paragraph({
                        children: [new TextRun({ text: cell, size: 24 })]
                    })],
                    width: { size: 33, type: WidthType.PERCENTAGE },
                })),
            });
        }
    });

    return new Table({
        rows: [
            new TableRow({
                children: [
                    new TableCell({
                        children: [new Paragraph({
                            children: [new TextRun({ text: title, bold: true, size: 24 })]
                        })],
                        columnSpan: 3,
                    }),
                ],
            }),
            ...tableRows,
        ],
    });
}

createChapter6().catch(console.error);
