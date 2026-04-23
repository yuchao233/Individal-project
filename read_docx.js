const AdmZip = require('adm-zip');
const fs = require('fs');
const path = require('path');

try {
    const zip = new AdmZip('e:\\demo2\\第五章乱.docx');
    const zipEntries = zip.getEntries();
    
    console.log('=== 文件结构 ===');
    zipEntries.forEach(entry => {
        console.log(entry.entryName);
    });
    
    const documentXml = zip.readAsText('word/document.xml');
    console.log('\n=== document.xml 内容 ===\n');
    console.log(documentXml);
    
    zip.extractAllTo('e:\\demo2\\docx_extracted', true);
    console.log('\n\n=== 已解压到 docx_extracted 目录 ===');
} catch (err) {
    console.error('错误:', err);
}
