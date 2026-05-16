export const formatDate = () => {
  const now = new Date()
  let hour: string | number = now.getHours()
  let minute: string | number = now.getMinutes()
  let second: string | number = now.getSeconds()
  if (hour < 10) hour = `0${hour}`
  if (minute < 10) minute = `0${minute}`
  if (second < 10) second = `0${second}`
  return `${hour}:${minute}:${second}`
}

function dateFormat(fmt: any, time: any) {
  const date = new Date(time)
  let ret
  const opt = {
    'Y+': date.getFullYear().toString(),
    'm+': (date.getMonth() + 1).toString(),
    'd+': date.getDate().toString(),
  } as any
  for (const k in opt) {
    ret = new RegExp('(' + k + ')').exec(fmt)
    if (ret) {
      fmt = fmt.replace(ret[1], ret[1].length === 1 ? opt[k] : opt[k].padStart(ret[1].length, '0'))
    }
  }
  return fmt
}

export const get1stAndToday = () => {
  const toData = new Date(new Date().toLocaleDateString()).getTime()
  const yesterdayStart = toData - 3600 * 24 * 1000
  const yesterdayEnd = yesterdayStart + 24 * 60 * 60 * 1000 - 1
  return [dateFormat('YYYY-mm-dd', yesterdayStart), dateFormat('YYYY-mm-dd', yesterdayEnd)]
}

export const getday = () => {
  const toData = new Date(new Date().toLocaleDateString()).getTime()
  const yesterdays = toData - 3600 * 24 * 1000
  return [dateFormat('YYYY.mm.dd', yesterdays), dateFormat('YYYY.mm.dd', toData)]
}

export const past7Day = () => {
  const toData = new Date(new Date().toLocaleDateString()).getTime()
  const past7daysStart = toData - 7 * 3600 * 24 * 1000
  const past7daysEnd = toData - 1
  return [dateFormat('YYYY-mm-dd', past7daysStart), dateFormat('YYYY-mm-dd', past7daysEnd)]
}

export const past30Day = () => {
  const toData = new Date(new Date().toLocaleDateString()).getTime()
  const past30daysStart = toData - 30 * 3600 * 24 * 1000
  const past30daysEnd = toData - 1
  return [dateFormat('YYYY-mm-dd', past30daysStart), dateFormat('YYYY-mm-dd', past30daysEnd)]
}

export const pastWeek = () => {
  const toData = new Date(new Date().toLocaleDateString()).getTime()
  const nowDayOfWeek = new Date().getDay()
  const weekStartData = toData - (nowDayOfWeek - 1) * 24 * 60 * 60 * 1000
  const weekEndData = toData + (7 - nowDayOfWeek) * 24 * 60 * 60 * 1000
  return [dateFormat('YYYY-mm-dd', weekStartData), dateFormat('YYYY-mm-dd', weekEndData)]
}

export const pastMonth = () => {
  const year = new Date().getFullYear()
  const month = new Date().getMonth()
  const monthStartData = new Date(year, month, 1).getTime()
  const monthEndData = new Date(year, month + 1, 0).getTime() + 24 * 60 * 60 * 1000 - 1
  return [dateFormat('YYYY-mm-dd', monthStartData), dateFormat('YYYY-mm-dd', monthEndData)]
}
