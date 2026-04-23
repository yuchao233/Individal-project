const fs = require('fs');

const buffer = fs.readFileSync('e:\\demo2\\第五章乱.docx');
console.log('文件大小:', buffer.length, 'bytes');
console.log('前100字节(hex):', buffer.slice(0, 100).toString('hex'));
console.log('前100字节(ascii):', buffer.slice(0, 100).toString('ascii').replace(/[^\x20-\x7E]/g, '.'));

const header = buffer.slice(0, 4).toString('hex');
console.log('\n文件头:', header);

if (header === '504b0304') {
    console.log('这是一个标准的ZIP/DOCX文件');
} else if (header === 'd0cf11e0') {
    console.log('这是一个旧的DOC文件(OLE格式)');
} else {
    console.log('未知文件格式');
}
